package cl.ufro.isoft.rickmorty.controller;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@RestController
public class CensoUbicacionController {

    private final RestClient api = RestClient.create("https://rickandmortyapi.com/api");

    @GetMapping("/locations/{id}/census")
    public ResponseEntity<?> obtenerCenso(@PathVariable("id") int id) {
        UbicacionApi ubicacion;

        try {
            ubicacion = api.get()
                    .uri("/location/{id}", id)
                    .retrieve()
                    .body(UbicacionApi.class);
        } catch (HttpClientErrorException.NotFound error) {
            return ResponseEntity.status(404)
                    .body(new ErrorUbicacion("Ubicación '" + id + "' no encontrada"));
        }

        List<ResidenteApi> residentes = consultarResidentes(ubicacion.residents());

        int vivos = 0;
        int muertos = 0;
        int desconocidos = 0;

        for (ResidenteApi residente : residentes) {
            switch (residente.status()) {
                case "Alive" -> vivos++;
                case "Dead" -> muertos++;
                case "unknown" -> desconocidos++;
            }
        }

        return ResponseEntity.ok(new CensoUbicacion(
                ubicacion.id(),
                ubicacion.name(),
                ubicacion.type(),
                ubicacion.dimension(),
                ubicacion.residents().size(),
                new EstadoResidentes(vivos, muertos, desconocidos)));
    }

    private List<ResidenteApi> consultarResidentes(List<String> urls) {
        if (urls.isEmpty()) {
            return List.of();
        }

        String ids = urls.stream()
                .map(url -> url.substring(url.lastIndexOf('/') + 1))
                .collect(Collectors.joining(","));

        var respuesta = api.get()
                .uri("/character/" + ids)
                .retrieve();

        if (urls.size() == 1) {
            return List.of(respuesta.body(ResidenteApi.class));
        }

        return Arrays.asList(respuesta.body(ResidenteApi[].class));
    }

    public record UbicacionApi(
            int id, String name, String type, String dimension, List<String> residents) {}

    public record ResidenteApi(String status) {}

    public record EstadoResidentes(int Alive, int Dead, int unknown) {}

    public record CensoUbicacion(
            int id, String nombre, String tipo, String dimension,
            int total_residentes, EstadoResidentes estado_residentes) {}

    public record ErrorUbicacion(String error) {}
}