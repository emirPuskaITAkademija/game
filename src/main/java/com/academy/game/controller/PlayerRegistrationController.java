package com.academy.game.controller;

import com.academy.game.player.PlayerDto;
import com.academy.game.player.PlayerPageResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

//http://localhost:8080/player
@RestController
@RequestMapping("/player")
@CrossOrigin(origins = "http://localhost:63342")
public class PlayerRegistrationController {
    private List<PlayerDto> players = new  ArrayList<>();

    @PostConstruct
    public void init() {

        List<String> firstNames = List.of(
                // 🇧🇦 Bosna
                "Amar", "Haris", "Edin", "Adnan", "Mirza",

                // 🇭🇷 Hrvatska
                "Ivan", "Luka", "Matej", "Marko", "Ante",

                // 🇷🇸 Srbija
                "Nikola", "Stefan", "Miloš", "Aleksandar", "Dušan",

                // 🇸🇮 Slovenija
                "Jan", "Luka", "Žan", "Nejc", "Tilen"
        );

        List<String> lastNames = List.of(
                // 🇧🇦 Bosna
                "Hodžić", "Delić", "Kadić", "Imamović", "Selimović",

                // 🇭🇷 Hrvatska
                "Horvat", "Kovač", "Babić", "Marić", "Novak",

                // 🇷🇸 Srbija
                "Petrović", "Jovanović", "Nikolić", "Ilić", "Stojanović",

                // 🇸🇮 Slovenija
                "Novak", "Kovačič", "Mlakar", "Zupančič", "Potočnik"
        );

        Random random = new Random();

        for (int i = 0; i < 100; i++) {
            String fullName =
                    firstNames.get(random.nextInt(firstNames.size())) + " " +
                            lastNames.get(random.nextInt(lastNames.size()));

            int age = 18 + random.nextInt(45);

            players.add(new PlayerDto(fullName, age));
        }
    }

    // action="http://localhost:8080/player/register   POST
    @PostMapping("/register")
    public ResponseEntity<String> registerPlayer(@RequestParam String ime,
                                                 @RequestParam String email) {

        String responseText = "Primljena prijava: ime '%s'".formatted(ime);
        return ResponseEntity.ok(responseText);
    }

    // action="http://localhost:8080/player/register   GET
    @GetMapping("/register")
    public ResponseEntity<String> registerPlayerViaGetMethod(@RequestParam String ime,
                                                 @RequestParam String email) {

        String responseText = "Primljena prijava: ime '%s'".formatted(ime);
        return ResponseEntity.ok(responseText);
    }

    @GetMapping("/list")
    public ResponseEntity<PlayerPageResponse> listPlayers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "ime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String ime,
            @RequestParam(required = false) Integer minBodovi
    ) {
        List<PlayerDto> rezultat = new ArrayList<>(players);

        if (ime != null && !ime.isBlank()) {
            rezultat = rezultat.stream()
                    .filter(player -> player.getIme().toLowerCase().contains(ime.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (minBodovi != null) {
            rezultat = rezultat.stream()
                    .filter(player -> player.getBodovi() >= minBodovi)
                    .collect(Collectors.toList());
        }

        Comparator<PlayerDto> comparator;

        if ("bodovi".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(PlayerDto::getBodovi);
        } else {
            comparator = Comparator.comparing(PlayerDto::getIme);
        }

        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }

        rezultat = rezultat.stream()
                .sorted(comparator)
                .collect(Collectors.toList());

        int totalElements = rezultat.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<PlayerDto> content;
        if (fromIndex >= totalElements) {
            content = List.of();
        } else {
            content = rezultat.subList(fromIndex, toIndex);
        }
        PlayerPageResponse response = new PlayerPageResponse(
                content,
                page,
                size,
                totalElements,
                totalPages
        );

        return ResponseEntity.ok(response);
    }
}
