package io.github.smiley4.strategygame.identity.user.domain

import io.github.smiley4.strategygame.identity.shared.HashedPassword
import io.github.smiley4.strategygame.identity.shared.Username
import io.github.smiley4.strategygame.shared.values.UserId

internal data class UserSnapshot(
    val id: UserId,
    val username: Username,
    val password: HashedPassword
)
