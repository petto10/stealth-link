package dev.stealthcompanion

import dev.stealthcompanion.core.social.IncomingNotification
import java.text.Normalizer

internal object SensitiveNotification {
    private val codeLabel = Regex(
        """\b(?:otp|passcode|one(?: | *\p{Pd} *)time|verification code|security code|codice di (?:verifica|sicurezza)|codice monouso|autenticazione a due fattori)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val standaloneNumber = Regex("""\p{Nd}{4,10}""")
    private val formatting = Regex("""\p{Cf}""")
    private val layoutWhitespace = Regex("""[\p{Z}\s]+""")

    fun containsCode(value: String): Boolean {
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
            .replace(formatting, "")
            .replace(layoutWhitespace, " ")
            .trim()
        return codeLabel.containsMatchIn(normalized) || standaloneNumber.matches(normalized)
    }

    fun containsCode(notification: IncomingNotification): Boolean {
        val metadata = sequenceOf(
            notification.title, notification.text, notification.sender, notification.conversation, notification.appName,
        )
        val conversation = notification.messages.asSequence().flatMap { sequenceOf(it.sender, it.text) }
        if ((metadata + conversation).filterNotNull().any(::containsCode)) return true
        val title = notification.title ?: return false
        val text = notification.text ?: return false
        return containsCode("$title $text")
    }
}
