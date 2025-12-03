package com.board.cicd

import org.springframework.stereotype.Service

@Service
class BoardService(
    private val boardRepository: BoardRepository
) {
    fun create(boardDTO: BoardDTO) {
        val boardEntity = BoardEntity(
            title = boardDTO.title,
            content = boardDTO.content,
            name = boardDTO.name
        )

        boardRepository.save(boardEntity)
    }

    fun findAll(): List<BoardEntity> {
        return boardRepository.findAll()
    }

    fun findById(id: Long): BoardEntity? {
        return boardRepository.findById(id).orElse(null)
    }

    fun update(id: Long, boardDTO: BoardDTO): BoardEntity? {
        val existingEntity = boardRepository.findById(id).orElse(null) ?: return null

        existingEntity.update(boardDTO)

        return boardRepository.save(existingEntity)
    }

    fun delete(id: Long) {
        boardRepository.deleteById(id)
    }
}
