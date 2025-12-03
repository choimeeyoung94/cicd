package com.board.cicd

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.time.LocalDateTime
import java.time.LocalTime

@Entity
data class BoardEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var title: String = "",

    var content: String = "",

    var name: String = "",

    var createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun update(boardDTO: BoardDTO) {
        this.title = boardDTO.title
        this.content = boardDTO.content
        this.name = boardDTO.name
    }
}
