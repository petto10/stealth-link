package dev.stealthcompanion.core.social

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull

class SocialPolicyTest {
    private val allowed = AppRule(enabled = true)
    private val source = IncomingNotification("note", "dev.example.unlisted", "Esempio", "Prove", "Ciao")

    @Test
    fun requiresOptInAndWorksWithAnyPackage() {
        assertNull(SocialPolicy.render(source, AppRule()))
        assertEquals(SocialMessage("note", "Prove · Esempio", "Ciao", source.packageName), SocialPolicy.render(source, allowed))
    }

    @Test
    fun silentAndOngoingEventsHaveIndependentSettings() {
        assertNull(SocialPolicy.render(source.copy(silent = true), allowed))
        assertNull(SocialPolicy.render(source.copy(ongoing = true), allowed.copy(allowSilent = true)))
        assertEquals("Ciao", SocialPolicy.render(source.copy(silent = true), allowed.copy(allowSilent = true))?.body)
        assertEquals("Ciao", SocialPolicy.render(source.copy(ongoing = true), allowed.copy(allowOngoing = true))?.body)
    }

    @Test
    fun sensitiveEventsAndGroupSummariesAreExcluded() {
        assertNull(SocialPolicy.render(source.copy(sensitive = true), allowed))
        assertNull(SocialPolicy.render(source.copy(groupSummary = true), allowed))
    }

    @Test
    fun supportsTitleOnlyBodyOnlyAndEmptyNotifications() {
        assertEquals("", SocialPolicy.render(source.copy(text = null), allowed)?.body)
        assertEquals("Esempio", SocialPolicy.render(source.copy(title = null), allowed)?.title)
        assertNull(SocialPolicy.render(source.copy(text = " \n ", title = null), allowed))
    }

    @Test
    fun filterUsesExactChannelIdsAndNormalizedConversationLabels() {
        val conversation = source.copy(channelId = "chat", conversation = " Squadra   A", conversationId = "room42")
        val rule = allowed.copy(allowedChannels = setOf("chat"), allowedConversations = setOf("squadra a"))
        assertEquals("Squadra   A · Esempio", SocialPolicy.render(conversation, rule)?.title)
        assertNull(SocialPolicy.render(conversation.copy(channelId = null), rule))
        assertNull(SocialPolicy.render(conversation, rule.copy(blockedConversations = setOf("room42"))))
    }

    @Test
    fun contactFilterUsesNormalizedLabelsAndExplicitId() {
        val notification = source.copy(sender = "Andre\u0301a", contactId = "contact:42")
        val rule = allowed.copy(allowedContacts = setOf("ANDRÉA"))
        assertEquals("Ciao — Andréa", SocialPolicy.render(notification, rule)?.body)
        assertNull(SocialPolicy.render(notification, rule.copy(blockedContacts = setOf("contact:42"))))
        assertNull(SocialPolicy.render(source, rule))
    }

    @Test
    fun groupConversationRetainsOrderedMessagesAndHidesBlockedSenders() {
        val latest = ConversationMessage("Gabriella", "Pronti? 🏁", 4)
        val notification = source.copy(
            conversation = "Gruppo",
            messages = listOf(
                latest,
                ConversationMessage("Ada", "Voilà", 3),
                ConversationMessage("Blocked", "private", 2),
                ConversationMessage("Zoe", "Prima", 1),
                latest,
            ),
        )
        val compact = SocialPolicy.render(notification, allowed.copy(blockedContacts = setOf("blocked")))
        assertEquals("Gruppo · Esempio", compact?.title)
        assertEquals("Pronti? 🏁 — Gabriella", compact?.body)
        assertNull(SocialPolicy.render(notification, allowed.copy(allowedContacts = setOf("elsewhere"))))
    }

    @Test
    fun retainsLatestThreeInGroupEvenWhenInputIsOutOfOrder() {
        val notification = source.copy(
            conversation = "Gruppo",
            messages = (5 downTo 1).map { ConversationMessage(null, "Msg $it", it.toLong()) },
        )
        assertEquals("Msg 5 · Msg 4 · Msg 3", SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)?.body)
    }

    @Test
    fun explicitMessageIdentitySuppressesRepeatedCopiesButPreservesEdits() {
        val note = ConversationMessage("Ada", "Prima", 1, messageId = "message-1")
        val notification = source.copy(messages = listOf(note, note, note.copy(text = "Modificata", timestamp = 2)))
        val message = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Ada · Esempio", message?.title)
        assertEquals("Modificata · Prima", message?.body)
        assertEquals(2, message?.conversationUpdate?.entries?.size)
    }

    @Test
    fun extendedAvoidsDuplicatingAppOrSenderAlreadyPresentInTheTitle() {
        val notification = source.copy(title = "ESEMPIO: Prove", sender = "Esempio")
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("ESEMPIO: Prove", extended?.title)
        assertEquals("Ciao", extended?.body)

        val compact = SocialPolicy.render(notification, allowed)
        assertEquals("ESEMPIO: Prove · Esempio", compact?.title)
        assertEquals("Ciao — Esempio", compact?.body)
    }

    @Test
    fun extendedAvoidsRepeatingAFullSourceTitleUsedAsSenderFallback() {
        val notification = source.copy(title = "Rete: ufficio", sender = "Rete: ufficio")
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Rete: ufficio · Esempio", extended?.title)
        assertEquals("Ciao", extended?.body)
    }

    @Test
    fun extendedPreservesSourceSenderFormattingAndConsecutiveGroupContext() {
        val notification = source.copy(
            conversation = "Squadra A",
            messages = listOf(
                ConversationMessage("Pino", "Da Pino", 1),
                ConversationMessage("Ada Rossi", "Poi al campo", 2),
                ConversationMessage("ADA\u00a0ROSSI", "Ada Rossi: Caffè pronto\nGià qui ☕", 3),
            ),
        )
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Squadra A · Esempio", extended?.title)
        assertEquals("Ada Rossi: Caffè pronto\nGià qui ☕ · Poi al campo · Da Pino — Pino", extended?.body)
    }

    @Test
    fun extendedPlacesNewContentBeforeSenderAndKeepsUnrelatedAppAndGroup() {
        val notification = source.copy(
            conversation = "Squadra",
            messages = listOf(
                ConversationMessage("Nora", "Prima", 1),
                ConversationMessage("Ada", "Caffè pronto · già qui", 2),
            ),
        )
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Squadra · Esempio", extended?.title)
        assertEquals("Caffè pronto · già qui — Ada · Prima — Nora", extended?.body)
    }

    @Test
    fun extendedCompactsBlankRowsAndLayoutSpacesWhileKeepingAllContentLines() {
        val notification = source.copy(
            appName = " Esempio\t Mobile ",
            title = "Avvisi\r\n rete",
            text = "  Caffè    pronto  \r\n\t\r\n  Già\u00a0 qui 👩🏽‍💻 \u2028 Porta il cavo \u2029  Torno subito  ",
            sender = " Lia \t Rossi ",
        )
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Avvisi rete · Esempio Mobile", extended?.title)
        assertEquals("Caffè pronto — Lia Rossi\nGià qui 👩🏽‍💻\nPorta il cavo\nTorno subito", extended?.body)

        val compact = SocialPolicy.render(notification, allowed)
        assertEquals("Avvisi\n rete · Esempio\t Mobile", compact?.title)
        assertEquals(
            "Caffè    pronto  \n\t\n  Già\u00a0 qui 👩🏽‍💻 \u2028 Porta il cavo \u2029  Torno subito — Lia \t Rossi",
            compact?.body,
        )
    }

    @Test
    fun extendedKeepsASenderSignatureAtItsAuthoredLine() {
        val notification = source.copy(sender = "Ada", text = "Caffè pronto \n\n   — Ada")
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Caffè pronto\n— Ada", extended?.body)
    }

    @Test
    fun extendedNormalizesGroupLabelsWithoutAddingDuplicateContext() {
        val notification = source.copy(
            appName = " Esempio\tMobile ",
            conversation = "Esempio\u00a0 Mobile · Squadra\nA",
            messages = listOf(ConversationMessage(" Lia  Rossi ", "In cima  \n\n  In fondo", 1)),
        )
        val extended = SocialPolicy.render(notification, allowed, format = SocialFormat.EXTENDED)
        assertEquals("Esempio Mobile · Squadra A", extended?.title)
        assertEquals("In cima — Lia Rossi\nIn fondo", extended?.body)
    }

    @Test
    fun onlyExtendedUnlockedOutputExposesAnExplicitSenderHint() {
        val unconfirmed = source.copy(sender = "Ada  Rossi")
        val confirmed = unconfirmed.copy(senderIsExplicit = true)
        assertNull(SocialPolicy.render(unconfirmed, allowed, format = SocialFormat.EXTENDED)?.sender)
        assertNull(SocialPolicy.render(confirmed, allowed)?.sender)
        assertEquals("Ada Rossi", SocialPolicy.render(confirmed, allowed, format = SocialFormat.EXTENDED)?.sender)
        assertNull(SocialPolicy.render(confirmed, allowed, locked = true, format = SocialFormat.EXTENDED)?.sender)
        val unlockedContents = SocialPolicy.render(
            confirmed, allowed, locked = true, privateWhenLocked = false, format = SocialFormat.EXTENDED,
        )
        assertEquals("Ciao — Ada Rossi", unlockedContents?.body)
        assertNull(unlockedContents?.sender)
    }

    @Test
    fun groupHintComesOnlyFromNewestAllowedEntryWithoutFallingBackToAndroidTitle() {
        val group = source.copy(
            title = "Unknown title",
            sender = "Blocked",
            senderIsExplicit = true,
            conversation = "Squadra",
            messages = listOf(
                ConversationMessage("Ada", "Primo", 1),
                ConversationMessage(null, "Anonimo", 2),
                ConversationMessage("Blocked", "Riservato", 3),
            ),
        )
        val rule = allowed.copy(blockedContacts = setOf("Blocked"))
        val rendered = SocialPolicy.render(group, rule, format = SocialFormat.EXTENDED)
        assertEquals("Anonimo · Primo — Ada", rendered?.body)
        assertNull(rendered?.sender)

        val known = group.copy(messages = group.messages.filterNot { it.sender == null })
        assertEquals("Ada", SocialPolicy.render(known, rule, format = SocialFormat.EXTENDED)?.sender)
        assertNull(SocialPolicy.render(known, rule, locked = true, format = SocialFormat.EXTENDED)?.sender)
    }

    @Test
    fun filteredGroupDoesNotExposeTheBlockedContactAsTheFallbackTitle() {
        val group = source.copy(
            title = "Blocked",
            sender = "Blocked",
            senderIsExplicit = true,
            messages = listOf(
                ConversationMessage(null, "Consentito", 1),
                ConversationMessage("Blocked", "Da escludere", 2),
            ),
        )
        val rule = allowed.copy(blockedContacts = setOf("Blocked"))
        for (format in SocialFormat.entries) {
            val rendered = SocialPolicy.render(group, rule, format = format)
            assertEquals("Esempio", rendered?.title)
            assertEquals("Consentito", rendered?.body)
            assertNull(rendered?.sender)
        }
    }

    @Test
    fun bodyOnlyCanHideTheApplicationNameWithLocalizedTitleFallback() {
        val notification = source.copy(title = null, text = "Ciao")
        val rendered = SocialPolicy.render(notification, allowed.copy(includeAppName = false), privateText = "Avviso")
        assertEquals("Avviso", rendered?.title)
        assertEquals("Ciao", rendered?.body)
    }

    @Test
    fun lockedModeShowsOnlyGenericTextAndOptionallyAppName() {
        val privateText = "Nuova notifica"
        val group = source.copy(sender = "Alessia", conversation = "Discussione privata")
        val masked = SocialPolicy.render(group, allowed, locked = true, privateText = privateText)
        assertEquals(SocialMessage("note", "Esempio", privateText, source.packageName), masked)
        val noAppName = SocialPolicy.render(group, allowed.copy(includeAppName = false), locked = true, privateText = privateText)
        assertEquals(SocialMessage("note", privateText, privateText, source.packageName), noAppName)
        assertEquals("Discussione privata · Esempio", SocialPolicy.render(group, allowed, locked = true, privateWhenLocked = false)?.title)
    }

    @Test
    fun stripsTransportControlCharactersAndPreservesUtf8Text() {
        val notification = source.copy(title = "Cafe\u0301 👩🏽‍💻", text = "日本語\r\nÈ qui\u0000")
        val rendered = SocialPolicy.render(notification, allowed.copy(includeAppName = false))
        assertEquals("Café 👩🏽‍💻", rendered?.title)
        assertEquals("日本語\nÈ qui", rendered?.body)
    }
}
