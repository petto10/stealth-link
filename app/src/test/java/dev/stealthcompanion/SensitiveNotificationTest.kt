package dev.stealthcompanion

import dev.stealthcompanion.core.social.ConversationMessage
import dev.stealthcompanion.core.social.IncomingNotification
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveNotificationTest {
    @Test fun recognizesEnglishAndItalianCodeLabels() {
        assertTrue(SensitiveNotification.containsCode("Your verification code is 123456"))
        assertTrue(SensitiveNotification.containsCode("Il tuo codice di sicurezza è 123456"))
        assertTrue(SensitiveNotification.containsCode("OTP"))
        assertTrue(SensitiveNotification.containsCode("  123456 "))
    }

    @Test fun aNumberInAnOrdinarySentenceIsNotItselfACode() {
        assertFalse(SensitiveNotification.containsCode("The invoice number is 123456"))
        assertFalse(SensitiveNotification.containsCode("Ci vediamo alle 12:30"))
    }

    @Test fun recognizesLabelsAndStandaloneCodesAcrossCommonNotificationLayouts() {
        assertTrue(SensitiveNotification.containsCode("Verification\n\tcode: 123456"))
        assertTrue(SensitiveNotification.containsCode("Codice di\u00a0veri\u200bfica: 123456"))
        assertTrue(SensitiveNotification.containsCode("Your one\u2011time code"))
        assertTrue(SensitiveNotification.containsCode("ＯＴＰ：１２３４５６"))
        assertTrue(SensitiveNotification.containsCode(" \u2067١٢٣٤٥٦\u2069 "))
        assertFalse(SensitiveNotification.containsCode("Fattura\n\t１２３４５６"))
    }

    @Test fun scansSenderConversationAndSplitTitleAndBodyBeforeForwarding() {
        val source = IncomingNotification("notification", "dev.example.chat", "Chat", title = "Nuovo messaggio", text = "Ciao")
        assertFalse(SensitiveNotification.containsCode(source.copy(sender = "Ada", conversation = "Squadra")))
        assertTrue(SensitiveNotification.containsCode(source.copy(sender = "Verification code 123456")))
        assertTrue(SensitiveNotification.containsCode(source.copy(conversation = "123456")))
        assertTrue(SensitiveNotification.containsCode(source.copy(messages = listOf(ConversationMessage("Codice monouso", "Ciao", 1)))))
        assertTrue(SensitiveNotification.containsCode(source.copy(title = "Codice di", text = "verifica 123456")))
    }
}
