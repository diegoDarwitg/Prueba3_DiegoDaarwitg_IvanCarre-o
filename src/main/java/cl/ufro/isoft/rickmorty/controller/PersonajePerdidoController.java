package cl.ufro.isoft.rickmorty.controller;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class PersonajePerdidoController {

    private final RestClient api = RestClient.create("https://rickandmortyapi.com/api");

    @GetMapping("/characters/lost")
    public List<LostCharacter> findLostCharacters() {
        String ids = IntStream.rangeClosed(1, 100)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));

        ApiCharacter[] characters = api.get()
                .uri("/character/" + ids)
                .retrieve()
                .body(ApiCharacter[].class);

        return Arrays.stream(characters)
                .filter(character -> "unknown".equalsIgnoreCase(character.status())
                        && "Alien".equalsIgnoreCase(character.species()))
                .sorted(Comparator.comparingInt(ApiCharacter::id))
                .map(character -> new LostCharacter(
                        character.id(),
                        character.name(),
                        character.gender(),
                        character.location().name(),
                        character.episode().size()))
                .toList();
    }

    public record ApiCharacter(
            int id, String name, String status, String species,
            String gender, ApiLocation location, List<String> episode) {}

    public record ApiLocation(String name) {}

    public record LostCharacter(
            int id, String nombre, String genero,
            String ubicacion_actual, int episodios) {}
}