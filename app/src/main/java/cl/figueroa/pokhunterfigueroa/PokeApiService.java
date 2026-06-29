package cl.figueroa.pokhunterfigueroa;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PokeApiService {

    @GET("pokemon")
    Call<PokemonListResponse> getPokemonList(@Query("limit") int limit);

    @GET("pokemon/{id}")
    Call<PokemonDetailResponse> getPokemonDetail(@Path("id") int id);

    @GET("pokemon/{name}")
    Call<PokemonDetailResponse> getPokemonByName(@Path("name") String name);

    class PokemonListResponse {
        public int count;
        public List<PokemonResult> results;
    }

    class PokemonResult {
        public String name;
        public String url;

        public int getIdFromUrl() {
            String clean = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
            String[] parts = clean.split("/");
            return Integer.parseInt(parts[parts.length - 1]);
        }
    }

    class PokemonDetailResponse {
        public int id;
        public String name;
        public Sprites sprites;
        public List<StatSlot> stats;
        public Cries cries;
    }

    class Sprites {
        public String front_default;
    }

    class StatSlot {
        public int base_stat;
        public Stat stat;
    }

    class Stat {
        public String name;
    }

    class Cries {
        public String latest;
    }
}
