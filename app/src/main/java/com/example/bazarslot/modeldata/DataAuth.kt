package com.example.bazarslot.modeldata

/** Data hasil login: access token, refresh token, dan profil pengguna. */
data class LoginData(
    val access_token: String = "",
    val refresh_token: String = "",
    val token_type: String = "Bearer",
    val berlaku_hingga: String? = null,
    val user: UserDto = UserDto(),
)

/** Data hasil perpanjangan access token. */
data class RefreshData(
    val access_token: String = "",
    val token_type: String? = null,
    val berlaku_hingga: String? = null,
    val user: UserDto? = null,
)
