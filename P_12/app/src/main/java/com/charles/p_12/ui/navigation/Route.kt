package com.charles.p_12.ui.navigation

import kotlinx.serialization.Serializable

sealed class Route(val name: String) {
    @Serializable object Login : Route("login")
    @Serializable object Home : Route("home")
    @Serializable object CategoryIndex : Route("category_index")
    @Serializable object CategoryCreate : Route("category_create")
}