package com.demobank.app.ui.theme

/**
 * Product domains in the Master Demo App.
 * Each domain owns its own color system and navigation subgraph.
 */
enum class AppDomain(val id: String) {
    ECOMMERCE("ecommerce"),
    HEALTHCARE("healthcare"),
    BFSI("bfsi"),
    TRAVEL("travel");

    companion object {
        fun fromId(id: String?): AppDomain =
            entries.firstOrNull { it.id == id } ?: BFSI
    }
}
