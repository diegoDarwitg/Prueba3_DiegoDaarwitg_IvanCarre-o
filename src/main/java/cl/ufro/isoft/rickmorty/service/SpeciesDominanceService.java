package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class SpeciesDominanceService {

    private final RestClient restClient =
            RestClient.create("https://rickandmortyapi.com/api");

    public SpeciesDominanceResponse obtenerDominancia(String species) {

        int pagina = 1;
        int totalPaginas;
        int totalPersonajes = 0;

        int mejorId = Integer.MAX_VALUE;
        String mejorNombre = "";
        int mayorEpisodios = -1;

        try {
            do {
                Map<?, ?> respuesta = obtenerPagina(species, pagina);

                Map<?, ?> info = (Map<?, ?>) respuesta.get("info");
                List<?> personajes = (List<?>) respuesta.get("results");

                totalPaginas = ((Number) info.get("pages")).intValue();
                totalPersonajes = ((Number) info.get("count")).intValue();

                for (Object objeto : personajes) {
                    Map<?, ?> personaje = (Map<?, ?>) objeto;

                    int id = ((Number) personaje.get("id")).intValue();
                    String nombre = (String) personaje.get("name");

                    List<?> episodios = (List<?>) personaje.get("episode");
                    int cantidadEpisodios = episodios.size();

                    if (cantidadEpisodios > mayorEpisodios ||
                            (cantidadEpisodios == mayorEpisodios
                                    && id < mejorId)) {

                        mayorEpisodios = cantidadEpisodios;
                        mejorId = id;
                        mejorNombre = nombre;
                    }
                }

                pagina++;

            } while (pagina <= totalPaginas);

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Especie no encontrada: " + species
            );
        }

        SpeciesDominanceResponse.PersonajeMasFrecuente mejor =
                new SpeciesDominanceResponse.PersonajeMasFrecuente(
                        mejorId,
                        mejorNombre,
                        mayorEpisodios
                );

        return new SpeciesDominanceResponse(
                species,
                totalPersonajes,
                mejor
        );
    }

    private Map<?, ?> obtenerPagina(String species, int pagina) {
        Map<?, ?> respuesta = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/character")
                        .queryParam("species", species)
                        .queryParam("page", pagina)
                        .build())
                .retrieve()
                .body(Map.class);

        if (respuesta == null) {
            throw new IllegalStateException(
                    "La API devolvió una respuesta vacía"
            );
        }

        return respuesta;
    }
}
