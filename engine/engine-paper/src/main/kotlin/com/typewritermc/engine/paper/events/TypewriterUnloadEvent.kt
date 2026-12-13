package com.typewritermc.engine.paper.events

import org.bukkit.Bukkit
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** Uses Bukkit's event-thread contract, including Folia's shutdown thread. */
class TypewriterUnloadEvent : Event(!Bukkit.isPrimaryThread()) {
    override fun getHandlers(): HandlerList = HANDLER_LIST

    companion object {
        @JvmStatic
        val HANDLER_LIST = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLER_LIST
    }
}
