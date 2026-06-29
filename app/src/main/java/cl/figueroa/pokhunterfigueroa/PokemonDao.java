package cl.figueroa.pokhunterfigueroa;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PokemonDao {

    @Insert
    long insert(PokemonEntity pokemon);

    @Query("SELECT * FROM pokemones")
    List<PokemonEntity> getAll();

    @Query("SELECT * FROM pokemones WHERE origen = :origen")
    List<PokemonEntity> getByOrigen(String origen);

    @Query("SELECT * FROM pokemones WHERE nombre = :nombre AND origen = :origen LIMIT 1")
    PokemonEntity getByNombreAndOrigen(String nombre, String origen);
}
