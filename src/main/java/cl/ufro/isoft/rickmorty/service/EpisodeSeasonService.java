package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.dto.EpisodeSeasonResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EpisodeSeasonService {

    private final RestClient restClient = RestClient.create(
            "https://rickandmortyapi.com/api"
    );

    public List<EpisodeSeasonResponse> obtenerEpisodios(int season) {

        String codigoTemporada = String.format("S%02d", season);

        List<EpisodeSeasonResponse> episodios = new ArrayList<>();

        int pagina = 1;
        int totalPaginas;

        do {
            final int paginaActual = pagina;

            Map<?, ?> respuesta = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/episode")
                            .queryParam("episode", codigoTemporada)
                            .queryParam("page", paginaActual)
                            .build())
                    .retrieve()
                    .body(Map.class);

            if (respuesta == null) {
                throw new IllegalStateException(
                        "La API devolvió una respuesta vacía"
                );
            }

            Map<?, ?> info = (Map<?, ?>) respuesta.get("info");

            totalPaginas = ((Number) info.get("pages")).intValue();

            List<?> resultados = (List<?>) respuesta.get("results");

            for (Object objeto : resultados) {

                Map<?, ?> episodio = (Map<?, ?>) objeto;

                String codigo = (String) episodio.get("episode");
                String nombre = (String) episodio.get("name");
                String fechaEmision = (String) episodio.get("air_date");

                List<?> personajes =
                        (List<?>) episodio.get("characters");

                int totalPersonajes = personajes.size();

                EpisodeSeasonResponse nuevoEpisodio =
                        new EpisodeSeasonResponse(
                                codigo,
                                nombre,
                                fechaEmision,
                                totalPersonajes
                        );

                episodios.add(nuevoEpisodio);
            }

            pagina++;

        } while (pagina <= totalPaginas);

        return episodios;
    }
}
