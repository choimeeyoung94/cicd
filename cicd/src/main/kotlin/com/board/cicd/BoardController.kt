package com.board.cicd

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/board")
class BoardController(
    private val boardService: BoardService
) {

    @PostMapping
    fun create(@RequestBody boardDTO: BoardDTO): ResponseEntity<String> {
        boardService.create(boardDTO)
        return ResponseEntity.status(HttpStatus.CREATED).body("Board created successfully")
    }

    @GetMapping
    fun getAll(): List<BoardDTO> {
        val boardEntities = boardService.findAll()
        return boardEntities.map { board ->
            BoardDTO(
                id = board.id,
                title = board.title,
                content = board.content,
                name = board.name,
                createdAt = board.createdAt
            )
        }
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<BoardDTO> {
        val board = boardService.findById(id)
        return if (board != null) {
            val boardDTO = BoardDTO(
                id = board.id,
                title = board.title,
                content = board.content,
                name = board.name,
                createdAt = board.createdAt
            )
            ResponseEntity.ok(boardDTO)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PatchMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody boardDTO: BoardDTO
    ): ResponseEntity<BoardDTO> {
        val updatedBoard = boardService.update(id, boardDTO)
        return if (updatedBoard != null) {
            val responseDTO = BoardDTO(
                id = updatedBoard.id,
                title = updatedBoard.title,
                content = updatedBoard.content,
                name = updatedBoard.name,
                createdAt = updatedBoard.createdAt
            )
            ResponseEntity.ok(responseDTO)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<String> {
        boardService.delete(id)
        return ResponseEntity.ok("Board deleted successfully")
    }
}
