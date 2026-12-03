package com.gps_g6.bestbiddertcg.app.navigation

enum class AppDestination(val route: String) {
    WELCOME("welcome"),
    LOGIN("login"),
    REGISTER("register"),
    CREATE_PROFILE("create_profile"),
    AVATAR_SELECTION("avat" +
            "ar_selection"),
    PREFERENCES("preferences"),
    MAIN("main"),
    EDIT_PROFILE("edit_profile"),
    CHANGE_PASSWORD("change_password"),
    SETTINGS("settings"),
    DELETE_ACCOUNT("delete_account"),
    DELETE_ACCOUNT_REQUESTED("delete_account_requested"),
    WALLET("wallet"),
    PRIVACY_POLICY("privacy_policy"),
    TERMS_AND_CONDITIONS("terms_and_conditions")
}