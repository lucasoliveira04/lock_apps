package com.lockapps

sealed class Routes(val route: String) {
    object Home : Routes("Home")
}