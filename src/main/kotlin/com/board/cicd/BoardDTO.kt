package com.board.cicd

import java.time.LocalDateTime

data class BoardDTO(
    val id: Long? = null,
    val title: String = "",
    val content: String = "",
    val name: String = "",
    val createdAt: LocalDateTime? = null
)
