package dev.stealthcompanion.core.social

import dev.stealthcompanion.core.protocol.ControllerSimulator
import dev.stealthcompanion.core.protocol.DisplayTextPolicy
import dev.stealthcompanion.core.protocol.ProtocolOptions
import dev.stealthcompanion.core.protocol.SocialPayload
import dev.stealthcompanion.core.protocol.SocialSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialPipelineTest {
    @Test fun arbitraryOptedInPackagesReachTheSimulatedDisplayInOrder() {
        val alpha = IncomingNotification(
            key = "a",
            packageName = "lab.example.alpha",
            appName = "Alpha",
            title = "Caffè",
            text = "Primo 🎮",
        )
        val beta = IncomingNotification(
            key = "b",
            packageName = "lab.example.beta",
            appName = "Beta",
            conversation = "Gruppo",
            messages = listOf(
                ConversationMessage("Anna", "Ciao", 1),
                ConversationMessage("Ivo", "Escluso", 2),
                ConversationMessage("Lia", "Alle nove", 3),
            ),
        )
        val appRule = AppRule(enabled = true, blockedContacts = setOf("Ivo"), includeAppName = false)
        val queue = SocialQueue(coalesceMs = 3)
        val session = SocialSession(ProtocolOptions(allowFragmentation = true))
        val display = ControllerSimulator(mtu = 23)

        assertNull(SocialPolicy.render(alpha, AppRule()))
        val first = requireNotNull(SocialPolicy.render(alpha, appRule))
        val second = requireNotNull(SocialPolicy.render(beta, appRule))
        assertTrue(queue.offer(first, 1))
        assertFalse(queue.offer(first, 2))
        assertTrue(queue.offer(second, 3))
        queue.offer(first.copy(body = "Aggiornato 🎮"), 4)

        assertEquals(2, queue.size)
        repeat(2) {
            val message = requireNotNull(queue.poll(6))
            val event = requireNotNull(session.publish(message.key, SocialPayload(message.title, message.body), 6))
            requireNotNull(display.receive(event) { request, mtu -> session.respond(request, mtu, 6) })
        }
        assertEquals(listOf("Caffè", "Gruppo"), display.displayed.map { it.title })
        assertEquals("Aggiornato 🎮", display.displayed.first().text)
        assertFalse(display.displayed.last().text.contains("Escluso"))
        assertTrue(display.displayed.last().text.contains("Alle nove — Lia"))
        assertNull(queue.poll(6))
    }

    @Test fun repeatedConversationTextCanReachTheDisplayAsTwoDifferentEvents() {
        val entry = ConversationMessage("Lia", "Ciao", 1)
        val input = IncomingNotification(
            key = "chat",
            packageName = "lab.example.chat",
            appName = "Chat",
            conversation = "Squadra",
        )
        val rule = AppRule(enabled = true)
        val queue = SocialQueue(coalesceMs = 0)
        val session = SocialSession(ProtocolOptions())
        val display = ControllerSimulator(mtu = 64)

        listOf(listOf(entry), listOf(entry, entry.copy(timestamp = 2))).forEachIndexed { index, messages ->
            val time = index.toLong()
            assertTrue(queue.offer(requireNotNull(SocialPolicy.render(input.copy(messages = messages), rule)), time))
            val outgoing = requireNotNull(queue.poll(time))
            val event = requireNotNull(session.publish(outgoing.deliveryKey, SocialPayload(outgoing.title, outgoing.body), time))
            requireNotNull(display.receive(event) { request, mtu -> session.respond(request, mtu, time) })
        }

        assertEquals(listOf("Ciao — Lia", "Ciao — Lia"), display.displayed.map { it.text })
    }

    @Test fun freshAllowedGroupMessagesReachTheSimulatedDisplayAsNumberedPages() {
        val delivered = ConversationMessage("Olga", "Ho già letto il messaggio", 4)
        val input = IncomingNotification(
            key = "group",
            packageName = "lab.example.chat",
            appName = "Chat",
            conversation = "Squadra",
            messages = listOf(
                ConversationMessage("Anna", "Caffè e una nuova partita 🎮. ".repeat(3), 2),
                ConversationMessage("Lia", "Pronti alle nove\nPortate le cuffie 🎧. ".repeat(3), 3),
                delivered,
                ConversationMessage("Ivo", "Da escludere", 5),
            ),
        )
        val rule = AppRule(enabled = true, blockedContacts = setOf("Ivo"))
        val queue = SocialQueue(coalesceMs = 0)
        val previous = requireNotNull(SocialPolicy.render(input.copy(messages = listOf(delivered)), rule, format = SocialFormat.EXTENDED))
        assertTrue(queue.offer(previous, 0))
        assertEquals("Olga", queue.poll(0)?.sender)

        val rendered = requireNotNull(SocialPolicy.render(input, rule, format = SocialFormat.EXTENDED))
        assertTrue(queue.offer(rendered, 1))
        val message = requireNotNull(queue.poll(1))
        assertEquals("Lia", message.sender)
        val bodyLimit = DisplayTextPolicy.DEFAULT_BODY_LIMIT_BYTES
        val plan = DisplayTextPolicy(bodyLimitBytes = bodyLimit, paged = true, compactLines = true)
            .render(SocialPayload(message.title, message.body), message.sender)
        val display = ControllerSimulator(mtu = 23, requestedMessageBytes = bodyLimit)
        val session = SocialSession()

        assertFalse(plan.truncated)
        assertTrue(plan.pages.size > 1)
        plan.pages.forEachIndexed { index, page ->
            assertEquals("${index + 1}/${plan.pages.size} Lia · Squadra · Chat", page.title)
            assertTrue(page.text.toByteArray(Charsets.UTF_8).size <= bodyLimit)
            val deliveryKey = "${message.deliveryKey.length}:${message.deliveryKey}:${index + 1}/${plan.pages.size}"
            val event = requireNotNull(session.publish(deliveryKey, page, 1, allowLongResponse = true))
            requireNotNull(display.receive(event) { request, mtu -> session.respond(request, mtu, 1) })
        }
        assertEquals(plan.pages.map { it.title }, display.displayed.map { it.title })
        val visibleBody = display.displayed.joinToString("") { it.text }
        assertEquals(message.body.replace('\n', ' '), visibleBody)
        assertFalse(visibleBody.contains("Ho già letto"))
        assertFalse(visibleBody.contains("Da escludere"))
        assertFalse(queue.offer(rendered, 2))
    }

    @Test fun lockedGroupNeverProvidesPersonalContextToTheSimulatedDisplay() {
        val input = IncomingNotification(
            key = "locked-chat",
            packageName = "lab.example.chat",
            appName = "Chat",
            conversation = "Conversazione privata",
            messages = listOf(ConversationMessage("Nome privato", "Dettaglio privato. ".repeat(30), 1)),
        )
        val rendered = requireNotNull(SocialPolicy.render(
            input, AppRule(enabled = true), locked = true, format = SocialFormat.EXTENDED, privateText = "Nuovo avviso",
        ))
        val queue = SocialQueue(coalesceMs = 0)
        assertTrue(queue.offer(rendered, 0))
        val message = requireNotNull(queue.poll(0))
        assertNull(message.sender)
        assertNull(message.conversationUpdate)
        assertEquals("Nuovo avviso", message.body)

        val plan = DisplayTextPolicy(paged = true).render(SocialPayload(message.body, message.body), message.sender)
        val page = plan.pages.single()
        val session = SocialSession()
        val display = ControllerSimulator(mtu = 23)
        val event = requireNotNull(session.publish(message.deliveryKey, page, 0, allowLongResponse = true))
        requireNotNull(display.receive(event) { request, mtu -> session.respond(request, mtu, 0) })
        val shown = display.displayed.single()
        assertEquals("Nuovo avviso", shown.title)
        assertEquals("Nuovo avviso", shown.text)
    }
}
