package com.avengers.command.controller;

import com.avengers.command.dto.ActionRequest;
import com.avengers.command.dto.StartGameRequest;
import com.avengers.command.entity.PlayerState;
import com.avengers.command.exception.ResourceNotFoundException;
import com.avengers.command.repository.PlayerStateRepository;
import com.avengers.command.service.AgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/play")
@Tag(name = "Game Play", description = "Endpoints for real-time gameplay actions (Server-Sent Events)")
public class GamePlayController {

    private final AgentService agentService;
    private final PlayerStateRepository playerRepo;

    public GamePlayController(AgentService agentService, PlayerStateRepository playerRepo) {
        this.agentService = agentService;
        this.playerRepo = playerRepo;
    }

    @Operation(summary = "Start the game", description = "Opens an SSE stream for the player's game session.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stream established successfully"),
            @ApiResponse(responseCode = "404", description = "Player not found", content = @Content(schema = @Schema(implementation = com.avengers.command.dto.ApiError.class)))
    })
    @PostMapping(value = "/start", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> startGame(@RequestBody StartGameRequest request) {
        PlayerState player = playerRepo.findById(request.playerId())
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + request.playerId()));

        return agentService.gameStart(player);
    }

    @Operation(summary = "Execute a player action", description = "Processes an action and streams the result via SSE.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Action processed and streaming started"),
            @ApiResponse(responseCode = "404", description = "Player not found", content = @Content(schema = @Schema(implementation = com.avengers.command.dto.ApiError.class)))
    })
    @PostMapping(value = "/action", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> playerAction(@RequestBody ActionRequest request) {
        PlayerState player = playerRepo.findById(request.playerId())
                .orElseThrow(() -> new ResourceNotFoundException("Player not found with ID: " + request.playerId()));

        return agentService.processPlayerAction(request.action(), player);
    }
}
