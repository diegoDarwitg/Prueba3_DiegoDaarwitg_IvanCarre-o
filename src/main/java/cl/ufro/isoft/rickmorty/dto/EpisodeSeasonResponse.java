package cl.ufro.isoft.rickmorty.dto;

public record EpisodeSeasonResponse(
        String codigo,
        String nombre,
        String fecha_emision,
        int total_personajes
) {
}