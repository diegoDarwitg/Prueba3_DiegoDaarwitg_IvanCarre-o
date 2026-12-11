package cl.ufro.isoft.rickmorty.dto;

public record SpeciesDominanceResponse(
        String especie,
        int total_personajes,
        PersonajeMasFrecuente personaje_mas_frecuente
) {
    public record PersonajeMasFrecuente(
    int id,
    String nombre,
    int episodios
    ) {
    }
}
