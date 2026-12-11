package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.EpisodeSeasonResponse;
import cl.ufro.isoft.rickmorty.service.EpisodeSeasonService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/episodes")
public class EpisodeSeasonController {

    private final EpisodeSeasonService service;

    public EpisodeSeasonController(EpisodeSeasonService service) {
        this.service = service;
    }

    @GetMapping("/season/{season}")
    public ResponseEntity<?> obtenerTemporada(
            @PathVariable int season) {

        if (season < 1 || season > 5) {
            return respuestaNoEncontrada(season);
        }

        List<EpisodeSeasonResponse> episodios =
                service.obtenerEpisodios(season);

        if (episodios.isEmpty()) {
            return respuestaNoEncontrada(season);
        }

        return ResponseEntity.ok(episodios);
    }

    private ResponseEntity<Map<String, String>>
    respuestaNoEncontrada(int season) {

        String mensaje = "Temporada '" + season +
                "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5";

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", mensaje));
    }
}
