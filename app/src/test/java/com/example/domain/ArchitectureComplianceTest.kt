package com.example.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ArchitectureComplianceTest {

    private fun resolveRepoFile(relativePath: String): File {
        val direct = File(relativePath)
        if (direct.exists()) return direct
        val parent = File("..", relativePath)
        if (parent.exists()) return parent
        return direct
    }

    @Test
    fun `parseRegistryJson parses bundled architecture-registry_json with 9 live repos at version 1_4_0`() {
        val rootFile = resolveRepoFile("architecture-registry.json")
        val doc = ArchitectureRegistry.parseRegistryJson(rootFile.readText())
        assertEquals("claude-code-review", doc.practiceId)
        assertEquals("Claude Code Review", doc.practiceName)
        assertEquals("1.4.0", doc.standardVersion)
        assertEquals("2026-12-30", doc.lastUpdated)
        assertEquals(
            listOf(
                ".github/workflows/claude.yml",
                ".github/workflows/pr-review.yml",
                ".github/workflows/prompts/pr-review.md"
            ),
            doc.requiredFiles
        )
        assertEquals(9, doc.repositories.size)

        val expectedIds = listOf(
            "AntaresAndBharani/crosstrainingapp",
            "AntaresAndBharani/retro-fighter",
            "AntaresAndBharani/darwin-trader",
            "AntaresAndBharani/gh-development-dashboard",
            "AntaresAndBharani/kerberito",
            "repo-examples/quant-trading-examples",
            "AntaresAndBharani/x-account-skills",
            "AntaresAndBharani/fractanomics-back",
            "AntaresAndBharani/fractanomics-front"
        )
        assertEquals(expectedIds, doc.repositories.map { it.repoId })
        assertTrue(doc.repositories.all { it.implemented })
        val byId = doc.repositories.associateBy { it.repoId }
        assertEquals("1.2.0", byId["AntaresAndBharani/crosstrainingapp"]?.syncedVersion)
        assertEquals("1.2.0", byId["AntaresAndBharani/gh-development-dashboard"]?.syncedVersion)
        assertEquals("1.2.0", byId["AntaresAndBharani/retro-fighter"]?.syncedVersion)
        assertEquals("1.2.0", byId["AntaresAndBharani/darwin-trader"]?.syncedVersion)
        assertEquals("1.2.0", byId["AntaresAndBharani/kerberito"]?.syncedVersion)
        assertEquals("1.2.0", byId["repo-examples/quant-trading-examples"]?.syncedVersion)
        assertEquals("1.4.0", byId["AntaresAndBharani/x-account-skills"]?.syncedVersion)
        assertEquals("1.4.0", byId["AntaresAndBharani/fractanomics-back"]?.syncedVersion)
        assertEquals("1.4.0", byId["AntaresAndBharani/fractanomics-front"]?.syncedVersion)
    }

    @Test
    fun `root architecture-registry_json and assets architecture-registry_json are byte-for-byte identical`() {
        val rootFile = resolveRepoFile("architecture-registry.json")
        val assetFile = resolveRepoFile("app/src/main/assets/architecture-registry.json")

        assertTrue("Root architecture-registry.json must exist", rootFile.exists())
        assertTrue("Asset architecture-registry.json must exist", assetFile.exists())

        val rootText = rootFile.readText().replace("\r\n", "\n").trim()
        val assetText = assetFile.readText().replace("\r\n", "\n").trim()
        assertEquals(rootText, assetText)

        val parsed = ArchitectureRegistry.parseRegistryJson(rootText)
        assertEquals("1.4.0", parsed.standardVersion)
        assertEquals(9, parsed.repositories.size)
    }

    @Test
    fun `evaluateRepoCompliance returns UP_TO_DATE when both workflow files exist and version matches`() {
        val doc = ArchitectureRegistry.DEFAULT_DOCUMENT
        val status = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "fractanomics-back",
            hasClaudeYml = true,
            hasPrReviewYml = true,
            registry = doc
        )

        assertEquals(ComplianceState.UP_TO_DATE, status.state)
        assertTrue(status.isImplemented)
        assertTrue(status.isUpToDate)
        assertEquals("1.4.0", status.syncedVersion)
        assertEquals("1.4.0", status.targetVersion)
        assertTrue(status.hasClaudeYml)
        assertTrue(status.hasPrReviewYml)
    }

    @Test
    fun `evaluateRepoCompliance returns OUTDATED when workflows exist on GitHub but registered version is older or missing`() {
        val doc = ArchitectureRegistry.DEFAULT_DOCUMENT
        val outdatedRepoStatus = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "crosstrainingapp",
            hasClaudeYml = true,
            hasPrReviewYml = true,
            registry = doc
        )

        assertEquals(ComplianceState.OUTDATED, outdatedRepoStatus.state)
        assertTrue(outdatedRepoStatus.isImplemented)
        assertFalse(outdatedRepoStatus.isUpToDate)
        assertEquals("1.2.0", outdatedRepoStatus.syncedVersion)
        assertEquals("1.4.0", outdatedRepoStatus.targetVersion)

        val bumpedTargetDoc = doc.copy(standardVersion = "2.0.0")
        val status = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "x-account-skills",
            hasClaudeYml = true,
            hasPrReviewYml = true,
            registry = bumpedTargetDoc
        )

        assertEquals(ComplianceState.OUTDATED, status.state)
        assertTrue(status.isImplemented)
        assertFalse(status.isUpToDate)
        assertEquals("1.4.0", status.syncedVersion)
        assertEquals("2.0.0", status.targetVersion)
    }

    @Test
    fun `evaluateRepoCompliance returns NOT_IMPLEMENTED when either claude_yml or pr-review_yml is missing`() {
        val doc = ArchitectureRegistry.DEFAULT_DOCUMENT
        val statusMissingPrReview = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "kerberito",
            hasClaudeYml = true,
            hasPrReviewYml = false,
            registry = doc
        )

        assertEquals(ComplianceState.NOT_IMPLEMENTED, statusMissingPrReview.state)
        assertFalse(statusMissingPrReview.isImplemented)
        assertFalse(statusMissingPrReview.isUpToDate)
    }

    @Test
    fun `evaluateRepoCompliance falls back to registry entry when offline or rate-limited`() {
        val doc = ArchitectureRegistry.DEFAULT_DOCUMENT
        val offlineCurrent = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "fractanomics-back",
            hasClaudeYml = null,
            hasPrReviewYml = null,
            registry = doc
        )

        assertEquals(ComplianceState.UP_TO_DATE, offlineCurrent.state)
        assertTrue(offlineCurrent.hasClaudeYml)
        assertTrue(offlineCurrent.hasPrReviewYml)

        val offlineOutdated = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "repo-examples",
            repo = "quant-trading-examples",
            hasClaudeYml = null,
            hasPrReviewYml = null,
            registry = doc
        )

        assertEquals(ComplianceState.OUTDATED, offlineOutdated.state)
        assertTrue(offlineOutdated.hasClaudeYml)
        assertTrue(offlineOutdated.hasPrReviewYml)

        val offlineUnknown = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "other",
            repo = "unregistered-repo",
            hasClaudeYml = null,
            hasPrReviewYml = null,
            registry = doc
        )
        assertEquals(ComplianceState.NOT_IMPLEMENTED, offlineUnknown.state)
        assertFalse(offlineUnknown.hasClaudeYml)
        assertFalse(offlineUnknown.hasPrReviewYml)
    }

    @Test
    fun `buildArchitectureComplianceSummary aggregates counts across 9 live repos plus extra repo and handles empty list`() {
        val emptySummary = ArchitectureRegistry.buildArchitectureComplianceSummary(emptyList())
        assertEquals(0, emptySummary.totalRepos)
        assertEquals(0, emptySummary.compliancePercent)
        assertEquals(0, com.example.domain.ArchitectureComplianceSummary().compliancePercent)

        val defaultSummary = ArchitectureRegistry.defaultComplianceSummary()
        assertEquals(9, defaultSummary.totalRepos)
        assertEquals(3, defaultSummary.upToDateCount)
        assertEquals(6, defaultSummary.outdatedCount)
        assertEquals(0, defaultSummary.notImplementedCount)
        assertEquals(9, defaultSummary.implementedCount)
        assertEquals(33, defaultSummary.compliancePercent)

        val extraStatus = RepoComplianceStatus(
            repoId = "custom/extra-repo",
            owner = "custom",
            repo = "extra-repo",
            techStack = "Custom",
            state = ComplianceState.NOT_IMPLEMENTED,
            isImplemented = false,
            isUpToDate = false,
            syncedVersion = null,
            targetVersion = "1.4.0",
            lastUpdated = null,
            hasClaudeYml = false,
            hasPrReviewYml = false
        )
        val summary = ArchitectureRegistry.buildArchitectureComplianceSummary(
            statuses = defaultSummary.repositories + extraStatus
        )

        assertEquals("1.4.0", summary.practice.standardVersion)
        assertEquals(10, summary.totalRepos)
        assertEquals(3, summary.upToDateCount)
        assertEquals(6, summary.outdatedCount)
        assertEquals(1, summary.notImplementedCount)
        assertEquals(9, summary.implementedCount)
        assertEquals(30, summary.compliancePercent)
    }

    @Test
    fun `formatComplianceVersionMeta renders consistent version strings for all compliance states`() {
        val upToDate = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "fractanomics-back",
            hasClaudeYml = true,
            hasPrReviewYml = true
        )
        assertEquals("v1.4.0 · 2026-12-29", ArchitectureRegistry.formatComplianceVersionMeta(upToDate))

        val outdated = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "AntaresAndBharani",
            repo = "crosstrainingapp",
            hasClaudeYml = true,
            hasPrReviewYml = true
        )
        assertEquals("v1.2.0 → v1.4.0 · 2026-11-29", ArchitectureRegistry.formatComplianceVersionMeta(outdated))

        val blankVersionOutdated = outdated.copy(syncedVersion = "", lastUpdated = null)
        assertEquals("unregistered → v1.4.0", ArchitectureRegistry.formatComplianceVersionMeta(blankVersionOutdated))

        val missing = ArchitectureRegistry.evaluateRepoCompliance(
            owner = "other",
            repo = "unregistered",
            hasClaudeYml = false,
            hasPrReviewYml = false
        )
        assertEquals("Target v1.4.0", ArchitectureRegistry.formatComplianceVersionMeta(missing))
    }

    @Test
    fun `gh-development-dashboard Claude Code Review and CI workflows satisfy standard v1_2_0 contract`() {
        val ciYml = resolveRepoFile(".github/workflows/ci.yml")
        val claudeYml = resolveRepoFile(".github/workflows/claude.yml")
        val prReviewYml = resolveRepoFile(".github/workflows/pr-review.yml")
        val prReviewPrompt = resolveRepoFile(".github/workflows/prompts/pr-review.md")
        val legacyMergeYml = resolveRepoFile(".github/workflows/merge.yml")

        assertTrue(".github/workflows/ci.yml must exist", ciYml.exists())
        assertTrue(".github/workflows/claude.yml must exist", claudeYml.exists())
        assertTrue(".github/workflows/pr-review.yml must exist", prReviewYml.exists())
        assertTrue(".github/workflows/prompts/pr-review.md must exist", prReviewPrompt.exists())
        assertFalse("Legacy .github/workflows/merge.yml must be removed", legacyMergeYml.exists())

        val ciText = ciYml.readText()
        assertTrue(ciText.contains("name: CI"))
        assertTrue(ciText.contains("testDebugUnitTest"))

        val claudeText = claudeYml.readText()
        assertTrue(claudeText.contains("name: Claude Code"))
        assertTrue(claudeText.contains("anthropics/claude-code-action@v1"))
        assertTrue(claudeText.contains("CLAUDE_CODE_OAUTH_TOKEN"))
        assertTrue(claudeText.contains("--model claude-opus-5-5 --effort high"))

        val prReviewText = prReviewYml.readText()
        assertTrue(prReviewText.contains("name: PR Review"))
        assertTrue(prReviewText.contains("ROUND_CAP: 3"))
        assertTrue(prReviewText.contains("<!-- pr-review-verdict -->"))
        assertTrue(prReviewText.contains("CI_WORKFLOW_NAME: \"CI\""))
        assertTrue(prReviewText.contains("[skip pr-review]"))
        assertTrue(prReviewText.contains("anthropics/claude-code-action@v1"))
        assertTrue(prReviewText.contains("--model claude-opus-5-5 --effort high --advisor opus"))
        assertTrue(prReviewText.contains("advisorModel"))
        assertTrue(prReviewText.contains("--permission-mode default"))
        assertTrue(prReviewText.contains("--disallowedTools \"Agent,Task\""))
        assertTrue(prReviewText.contains("Fail when review produced no verdict"))

        val promptText = prReviewPrompt.readText()
        assertTrue(promptText.contains("pr_review_output.json"))
        assertTrue(promptText.contains("APPROVED"))
        assertTrue(promptText.contains("CHANGES_REQUESTED"))
        assertTrue(promptText.contains("Advisor Mode Guidance"))
        assertTrue(promptText.contains("run_in_background"))
        assertTrue(promptText.contains("docs/architecture.md"))
    }

    @Test
    fun `architecture diagram standard rule, prompt hooks, README link, and baseline docs_architecture_md exist`() {
        val archDoc = resolveRepoFile("docs/architecture.md")
        val readme = resolveRepoFile("README.md")
        val gemini = resolveRepoFile("GEMINI.md")
        val rule1 = resolveRepoFile(".agents/rules/01_global_plan_workflow.md")
        val rule2 = resolveRepoFile(".agents/rules/02_global_pre_pr_audit_and_ci_watch.md")
        val rule3 = resolveRepoFile(".agents/rules/03_global_architecture_diagram_standard.md")
        val ghPrReviewPrompt = resolveRepoFile(".github/workflows/prompts/pr-review.md")
        val devImplementPrompt = resolveRepoFile(".antigravity/tasks/dev-test-implement.md")
        val devFixupPrompt = resolveRepoFile(".antigravity/tasks/dev-test-fixup.md")
        val localPrReviewPrompt = resolveRepoFile(".claude/tasks/pr-review.md")

        listOf(
            archDoc,
            readme,
            gemini,
            rule1,
            rule2,
            rule3,
            ghPrReviewPrompt,
            devImplementPrompt,
            devFixupPrompt,
            localPrReviewPrompt
        ).forEach { file ->
            assertTrue("${file.path} must exist", file.exists())
        }

        val archText = archDoc.readText()
        assertTrue(archText.contains("View 1"))
        assertTrue(archText.contains("View 2"))
        assertTrue(archText.contains("System & Infrastructure Inventory"))
        assertTrue(archText.contains("Functionality"))
        assertTrue(archText.contains("Automation & Pipeline Matrix"))
        assertTrue(archText.contains("```mermaid"))

        assertTrue(readme.readText().contains("docs/architecture.md"))

        val geminiText = gemini.readText()
        assertTrue(geminiText.contains("### 4."))
        assertTrue(geminiText.contains("docs/architecture.md"))

        val rule3Text = rule3.readText()
        assertTrue(rule3Text.contains("trigger: always_on"))
        assertTrue(rule3Text.contains("docs/architecture.md"))

        listOf(rule1, rule2, ghPrReviewPrompt, devImplementPrompt, devFixupPrompt, localPrReviewPrompt).forEach { file ->
            assertTrue("${file.path} must reference docs/architecture.md", file.readText().contains("docs/architecture.md"))
        }
    }
}
