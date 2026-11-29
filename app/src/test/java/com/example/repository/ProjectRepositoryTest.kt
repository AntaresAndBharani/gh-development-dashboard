package com.example.repository

import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.local.StatusTransitionDao
import com.example.data.local.StatusTransitionEntity
import com.example.data.remote.CommentDto
import com.example.data.remote.GitHubService
import com.example.data.remote.IssueDto
import com.example.data.remote.IssueEventDto
import com.example.data.remote.LabelDto
import com.example.data.remote.PullRequestDto
import com.example.data.remote.RepoContentDto
import com.example.data.remote.RepoDto
import com.example.data.remote.SubIssueDto
import com.example.domain.ArchitectureRegistry
import com.example.domain.ComplianceState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class FakeStatusTransitionDao : StatusTransitionDao {
    private val transitions = mutableListOf<StatusTransitionEntity>()

    override fun getAllTransitions(): Flow<List<StatusTransitionEntity>> {
        return flowOf(transitions.toList())
    }

    override suspend fun getAllTransitionsSync(): List<StatusTransitionEntity> {
        return transitions.toList()
    }

    override fun getTransitionsForRepo(owner: String, repo: String): Flow<List<StatusTransitionEntity>> {
        return flowOf(transitions.filter { it.owner == owner && it.repo == repo })
    }

    override suspend fun getTransitionsForRepoSync(owner: String, repo: String): List<StatusTransitionEntity> {
        return transitions.filter { it.owner == owner && it.repo == repo }
    }

    override fun getTransitionsForIssue(issueId: String): Flow<List<StatusTransitionEntity>> {
        return flowOf(transitions.filter { it.issueId == issueId })
    }

    override suspend fun getTransitionsForIssueSync(issueId: String): List<StatusTransitionEntity> {
        return transitions.filter { it.issueId == issueId }
    }

    override suspend fun insertTransitions(transitions: List<StatusTransitionEntity>) {
        this.transitions.addAll(transitions)
    }

    override suspend fun insertTransition(transition: StatusTransitionEntity) {
        this.transitions.add(transition)
    }

    override suspend fun deleteTransitionsForIssue(issueId: String) {
        this.transitions.removeAll { it.issueId == issueId }
    }

    override suspend fun deleteTransitionsForRepo(owner: String, repo: String) {
        this.transitions.removeAll { it.owner == owner && it.repo == repo }
    }

    override suspend fun clearAll() {
        this.transitions.clear()
    }
}

class FakeProjectDao : ProjectDao {
    private val projects = mutableListOf<ProjectEntity>()

    override fun getAllProjects(): Flow<List<ProjectEntity>> {
        return flowOf(projects.toList())
    }

    override suspend fun insertProject(project: ProjectEntity) {
        projects.removeAll { it.id == project.id }
        projects.add(project)
    }

    override suspend fun deleteProjectById(id: String) {
        projects.removeAll { it.id == id }
    }
}

class FakeGitHubService : GitHubService {
    var issueEventsToReturn: List<IssueEventDto> = emptyList()
    var shouldThrowOnEvents: Boolean = false
    val missingContentPaths = mutableSetOf<String>()
    var shouldThrowNetworkErrorOnContent: Boolean = false
    var shouldThrowCancellationOnContent: Boolean = false

    override suspend fun getRepo(owner: String, repo: String): RepoDto {
        return RepoDto(name = repo, fullName = "$owner/$repo", description = "Test", stargazersCount = 0)
    }

    override suspend fun getIssues(
        owner: String,
        repo: String,
        state: String,
        labels: String?,
        perPage: Int
    ): List<IssueDto> = emptyList()

    override suspend fun getPullRequests(
        owner: String,
        repo: String,
        state: String,
        perPage: Int
    ): List<PullRequestDto> = emptyList()

    override suspend fun getIssueComments(
        owner: String,
        repo: String,
        issueNumber: Int
    ): List<CommentDto> = emptyList()

    override suspend fun getSubIssues(
        owner: String,
        repo: String,
        issueNumber: Int,
        perPage: Int
    ): List<SubIssueDto> = emptyList()

    override suspend fun getIssueEvents(
        owner: String,
        repo: String,
        issueNumber: Int,
        perPage: Int
    ): List<IssueEventDto> {
        if (shouldThrowOnEvents) {
            throw RuntimeException("Network error")
        }
        return issueEventsToReturn
    }

    override suspend fun getIssue(owner: String, repo: String, issueNumber: Int): IssueDto {
        throw NotImplementedError()
    }

    override suspend fun getPullRequest(owner: String, repo: String, pullNumber: Int): PullRequestDto {
        throw NotImplementedError()
    }

    override suspend fun getRepoFileContent(owner: String, repo: String, path: String): RepoContentDto {
        if (shouldThrowCancellationOnContent) {
            throw CancellationException("Simulated cancellation")
        }
        if (shouldThrowNetworkErrorOnContent) {
            throw RuntimeException("Simulated network timeout")
        }
        if (missingContentPaths.contains("$owner/$repo:$path") || missingContentPaths.contains(path)) {
            val errorBody = """{"message":"Not Found"}""".toResponseBody("application/json".toMediaType())
            throw HttpException(Response.error<RepoContentDto>(404, errorBody))
        }
        return RepoContentDto(
            name = path.substringAfterLast('/'),
            path = path,
            sha = "dummy-sha",
            type = "file"
        )
    }
}

class ProjectRepositoryTest {

    private lateinit var projectDao: FakeProjectDao
    private lateinit var statusTransitionDao: FakeStatusTransitionDao
    private lateinit var gitHubService: FakeGitHubService
    private lateinit var repository: ProjectRepository

    @Before
    fun setUp() {
        projectDao = FakeProjectDao()
        statusTransitionDao = FakeStatusTransitionDao()
        gitHubService = FakeGitHubService()
        repository = ProjectRepository(
            projectDao = projectDao,
            gitHubService = gitHubService,
            statusTransitionDao = statusTransitionDao
        )
    }

    @Test
    fun fetchAndCacheIssueTransitions_persistsTransitionsInDao() = runTest {
        gitHubService.issueEventsToReturn = listOf(
            IssueEventDto(
                event = "labeled",
                label = LabelDto(name = "status:definition", color = "ededed"),
                createdAt = "2026-08-27T08:00:00Z"
            ),
            IssueEventDto(
                event = "commented",
                label = null,
                createdAt = "2026-08-27T09:00:00Z"
            ),
            IssueEventDto(
                event = "labeled",
                label = LabelDto(name = "status:ready-for-architect", color = "fbca04"),
                createdAt = "2026-08-27T10:00:00Z"
            )
        )

        val result = repository.fetchAndCacheIssueTransitions("owner", "repo", 42)

        assertEquals(2, result.size)
        assertEquals("owner/repo#42", result[0].issueId)
        assertEquals("status:definition", result[0].labelName)
        assertEquals("2026-08-27T08:00:00Z", result[0].timestamp)
        assertEquals("owner/repo#42", result[1].issueId)
        assertEquals("status:ready-for-architect", result[1].labelName)
        assertEquals("2026-08-27T10:00:00Z", result[1].timestamp)

        val cachedInDao = statusTransitionDao.getTransitionsForIssueSync("owner/repo#42")
        assertEquals(2, cachedInDao.size)
        assertEquals("status:definition", cachedInDao[0].labelName)
        assertEquals("status:ready-for-architect", cachedInDao[1].labelName)
    }

    @Test
    fun fetchAndCacheIssueTransitions_replacesPreviousTransitionsForIssue() = runTest {
        statusTransitionDao.insertTransition(
            StatusTransitionEntity(
                issueId = "owner/repo#42",
                owner = "owner",
                repo = "repo",
                issueNumber = 42,
                labelName = "status:old-stage",
                timestamp = "2026-08-26T12:00:00Z"
            )
        )

        gitHubService.issueEventsToReturn = listOf(
            IssueEventDto(
                event = "labeled",
                label = LabelDto(name = "status:in-progress", color = "0075ca"),
                createdAt = "2026-08-27T14:00:00Z"
            )
        )

        val result = repository.fetchAndCacheIssueTransitions("owner", "repo", 42)

        assertEquals(1, result.size)
        assertEquals("status:in-progress", result[0].labelName)

        val cachedInDao = statusTransitionDao.getTransitionsForIssueSync("owner/repo#42")
        assertEquals(1, cachedInDao.size)
        assertEquals("status:in-progress", cachedInDao[0].labelName)
    }

    @Test
    fun fetchAndCacheIssueTransitions_handlesErrorGracefully() = runTest {
        gitHubService.shouldThrowOnEvents = true

        val result = repository.fetchAndCacheIssueTransitions("owner", "repo", 42)

        assertTrue(result.isEmpty())
        val cachedInDao = statusTransitionDao.getTransitionsForIssueSync("owner/repo#42")
        assertTrue(cachedInDao.isEmpty())
    }

    @Test
    fun checkRepoArchitectureCompliance_returnsUpToDateWhenBothWorkflowsExistAndInRegistry() = runTest {
        val status = repository.checkRepoArchitectureCompliance("AntaresAndBharani", "crosstrainingapp")
        assertEquals(ComplianceState.UP_TO_DATE, status.state)
        assertTrue(status.hasClaudeYml)
        assertTrue(status.hasPrReviewYml)
        assertEquals("1.2.0", status.syncedVersion)
        assertEquals("1.2.0", status.targetVersion)
    }

    @Test
    fun checkRepoArchitectureCompliance_returnsOutdatedWhenBothWorkflowsExistAtOlderRegisteredVersion() = runTest {
        val outdatedDoc = ArchitectureRegistry.DEFAULT_DOCUMENT.copy(
            repositories = ArchitectureRegistry.DEFAULT_DOCUMENT.repositories.map { entry ->
                if (entry.repoId == "repo-examples/quant-trading-examples") {
                    entry.copy(syncedVersion = "1.1.0")
                } else {
                    entry
                }
            }
        )
        val outdatedRepo = ProjectRepository(
            projectDao = projectDao,
            gitHubService = gitHubService,
            statusTransitionDao = statusTransitionDao,
            architectureRegistry = outdatedDoc
        )
        val status = outdatedRepo.checkRepoArchitectureCompliance("repo-examples", "quant-trading-examples")
        assertEquals(ComplianceState.OUTDATED, status.state)
        assertTrue(status.hasClaudeYml)
        assertTrue(status.hasPrReviewYml)
        assertEquals("1.1.0", status.syncedVersion)
        assertEquals("1.2.0", status.targetVersion)
    }

    @Test
    fun checkRepoArchitectureCompliance_returnsNotImplementedWhenWorkflowReturns404() = runTest {
        gitHubService.missingContentPaths.add(".github/workflows/pr-review.yml")

        val status = repository.checkRepoArchitectureCompliance("AntaresAndBharani", "kerberito")
        assertEquals(ComplianceState.NOT_IMPLEMENTED, status.state)
        assertTrue(status.hasClaudeYml)
        assertFalse(status.hasPrReviewYml)
    }

    @Test
    fun checkRepoArchitectureCompliance_fallsBackToRegistryWhenNetworkThrows() = runTest {
        gitHubService.shouldThrowNetworkErrorOnContent = true

        val currentStatus = repository.checkRepoArchitectureCompliance("AntaresAndBharani", "crosstrainingapp")
        assertEquals(ComplianceState.UP_TO_DATE, currentStatus.state)
        assertTrue(currentStatus.hasClaudeYml)
        assertTrue(currentStatus.hasPrReviewYml)

        val outdatedDoc = ArchitectureRegistry.DEFAULT_DOCUMENT.copy(
            repositories = ArchitectureRegistry.DEFAULT_DOCUMENT.repositories.map { entry ->
                if (entry.repoId == "AntaresAndBharani/retro-fighter") {
                    entry.copy(syncedVersion = "1.1.0")
                } else {
                    entry
                }
            }
        )
        val outdatedRepo = ProjectRepository(
            projectDao = projectDao,
            gitHubService = gitHubService,
            statusTransitionDao = statusTransitionDao,
            architectureRegistry = outdatedDoc
        )
        val outdatedStatus = outdatedRepo.checkRepoArchitectureCompliance("AntaresAndBharani", "retro-fighter")
        assertEquals(ComplianceState.OUTDATED, outdatedStatus.state)
        assertTrue(outdatedStatus.hasClaudeYml)
        assertTrue(outdatedStatus.hasPrReviewYml)
    }

    @Test
    fun checkRepoArchitectureCompliance_propagatesCancellationInsteadOfFallingBack() = runTest {
        gitHubService.shouldThrowCancellationOnContent = true

        val thrown = try {
            repository.checkRepoArchitectureCompliance("AntaresAndBharani", "retro-fighter")
            null
        } catch (e: CancellationException) {
            e
        }
        assertNotNull(thrown)
    }

    @Test
    fun seedLiveProjectsIfEmpty_insertsAll6LiveProjectsFromRegistry() = runTest {
        repository.seedLiveProjectsIfEmpty()

        val stored = projectDao.getAllProjects().first()
        assertEquals(6, stored.size)
        assertTrue(stored.any { it.id == "AntaresAndBharani/crosstrainingapp" })
        assertTrue(stored.any { it.id == "AntaresAndBharani/retro-fighter" })
        assertTrue(stored.any { it.id == "AntaresAndBharani/darwin-trader" })
        assertTrue(stored.any { it.id == "AntaresAndBharani/gh-development-dashboard" })
        assertTrue(stored.any { it.id == "AntaresAndBharani/kerberito" })
        assertTrue(stored.any { it.id == "repo-examples/quant-trading-examples" })
    }

    @Test
    fun seedLiveProjectsIfEmpty_backfillsMissingCanonicalReposWithoutDuplicatingExisting() = runTest {
        // Simulate an existing installation seeded with the original 5 repositories (one stored with
        // different casing) plus a user-added custom repository.
        projectDao.insertProject(ProjectEntity(id = "antaresandbharani/crosstrainingapp", owner = "antaresandbharani", repo = "crosstrainingapp"))
        listOf("retro-fighter", "darwin-trader", "gh-development-dashboard", "kerberito").forEach { repo ->
            projectDao.insertProject(ProjectEntity(id = "AntaresAndBharani/$repo", owner = "AntaresAndBharani", repo = repo))
        }
        projectDao.insertProject(ProjectEntity(id = "custom/extra-repo", owner = "custom", repo = "extra-repo"))

        repository.seedLiveProjectsIfEmpty()
        repository.seedLiveProjectsIfEmpty()

        val stored = projectDao.getAllProjects().first()
        assertEquals(7, stored.size)
        assertEquals(1, stored.count { it.id.equals("AntaresAndBharani/crosstrainingapp", ignoreCase = true) })
        assertTrue(stored.any { it.id == "antaresandbharani/crosstrainingapp" })
        assertTrue(stored.any { it.id == "custom/extra-repo" })
        assertTrue(stored.any { it.id == "repo-examples/quant-trading-examples" && it.owner == "repo-examples" && it.repo == "quant-trading-examples" })
    }
}
