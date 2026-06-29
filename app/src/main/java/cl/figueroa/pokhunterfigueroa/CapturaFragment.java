package cl.figueroa.pokhunterfigueroa;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CapturaFragment extends Fragment implements CapturaAdapter.OnCapturarListener {

    private ListView listView;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private List<PokemonItem> pokemonItems;
    private CapturaAdapter adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private RequestQueue requestQueue;

    private static final String URL_DOCENTE = "http://10.0.2.2:3000/pokemones";
    private static final String[] POKEMONES_PROPIOS = {
            "Froakie", "Applin", "Metagross", "Amoonguss", "Armarouge"
    };

    private final Retrofit pokeRetrofit = new Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    private final PokeApiService pokeApi = pokeRetrofit.create(PokeApiService.class);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_captura, container, false);

        listView = view.findViewById(R.id.listview_captura);
        progressBar = view.findViewById(R.id.progress_captura);
        tvEmpty = view.findViewById(R.id.tv_empty_captura);

        pokemonItems = new ArrayList<>();
        adapter = new CapturaAdapter(requireContext(), pokemonItems, this);
        listView.setAdapter(adapter);

        requestQueue = Volley.newRequestQueue(requireContext());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPokemones();
    }

    private void cargarPokemones() {
        if (!NetworkUtil.isConnected(requireContext())) {
            tvEmpty.setText(R.string.sin_internet);
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            return;
        }

        mostrarCargando(true);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, URL_DOCENTE,
                response -> {
                    if (!isAdded()) return;
                    procesarJsonDocente(response);
                },
                error -> {
                    if (!isAdded()) return;
                    mostrarError("Error de conexi\u00f3n: " + error.getMessage());
                });

        stringRequest.setTag(this);
        requestQueue.add(stringRequest);
    }

    private void procesarJsonDocente(String json) {
        executor.execute(() -> {
            try {
                List<PokemonDocente> listaDocente = new ArrayList<>();

                try {
                    JSONArray jsonArray = new JSONArray(json);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        listaDocente.add(parsearPokemonDocente(obj));
                    }
                } catch (JSONException e) {
                    try {
                        JSONObject jsonObject = new JSONObject(json);
                        JSONArray jsonArray = jsonObject.optJSONArray("pokemones");
                        if (jsonArray != null) {
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject obj = jsonArray.getJSONObject(i);
                                listaDocente.add(parsearPokemonDocente(obj));
                            }
                        } else {
                            mainHandler.post(() -> mostrarError("Formato JSON no reconocido"));
                            return;
                        }
                    } catch (JSONException e2) {
                        mainHandler.post(() -> mostrarError("Formato JSON no reconocido"));
                        return;
                    }
                }

                if (listaDocente.isEmpty()) {
                    mainHandler.post(() -> {
                        mostrarCargando(false);
                        Toast.makeText(getContext(), "No se encontraron pok\u00e9mon en los datos", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                List<PokemonItem> items = new ArrayList<>();
                for (PokemonDocente pd : listaDocente) {
                    PokemonItem item = buscarEnPokeApi(pd);
                    items.add(item);
                }

                mainHandler.post(() -> {
                    pokemonItems.clear();
                    pokemonItems.addAll(items);
                    adapter.notifyDataSetChanged();
                    mostrarCargando(false);

                    if (items.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        listView.setVisibility(View.GONE);
                        tvEmpty.setText("No se pudieron cargar los datos");
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        listView.setVisibility(View.VISIBLE);
                    }
                });

            } catch (Exception e) {
                mainHandler.post(() -> mostrarError("Error al procesar: " + e.getMessage()));
            }
        });
    }

    private PokemonDocente parsearPokemonDocente(JSONObject obj) throws JSONException {
        String nombre = obj.optString("nombre", "");
        int hp = obj.optInt("hp", 0);
        int ataque = obj.optInt("ataque", 0);
        int defensa = obj.optInt("defensa", 0);
        Integer spAtk = obj.has("sp_atk") ? obj.optInt("sp_atk", 0) : null;
        Integer spDef = obj.has("sp_def") ? obj.optInt("sp_def", 0) : null;
        Integer speed = obj.has("speed") ? obj.optInt("speed", 0) : null;
        String entrenador = obj.optString("entrenador", null);
        if (entrenador != null && entrenador.isEmpty()) {
            entrenador = null;
        }
        return new PokemonDocente(nombre, hp, ataque, defensa, spAtk, spDef, speed, entrenador);
    }

    private PokemonItem buscarEnPokeApi(PokemonDocente pd) {
        String nombreLower = pd.getNombre() != null ? pd.getNombre().toLowerCase().trim() : "";

        try {
            Response<PokeApiService.PokemonDetailResponse> response =
                    pokeApi.getPokemonByName(nombreLower).execute();

            if (response.isSuccessful() && response.body() != null) {
                PokeApiService.PokemonDetailResponse detail = response.body();
                String spriteUrl = detail.sprites != null ? detail.sprites.front_default : null;
                String cryUrl = detail.cries != null ? detail.cries.latest : null;

                return new PokemonItem(
                        pd.getNombre(),
                        spriteUrl,
                        cryUrl,
                        pd.getHp(),
                        pd.getAtaque(),
                        pd.getDefensa(),
                        pd.getSpAtk(),
                        pd.getSpDef(),
                        pd.getSpeed(),
                        pd.getEntrenador(),
                        "LOCAL"
                );
            } else if (response.errorBody() != null) {
                response.errorBody().close();
            }
        } catch (Exception ignored) {
        }

        return new PokemonItem(
                pd.getNombre(),
                null,
                null,
                pd.getHp(),
                pd.getAtaque(),
                pd.getDefensa(),
                pd.getSpAtk(),
                pd.getSpDef(),
                pd.getSpeed(),
                pd.getEntrenador(),
                "LOCAL"
        );
    }

    private boolean esPokemonPropio(String nombre) {
        if (nombre == null) return false;
        for (String p : POKEMONES_PROPIOS) {
            if (p.equalsIgnoreCase(nombre.trim())) return true;
        }
        return false;
    }

    @Override
    public void onCapturar(PokemonItem item, int position) {
        if (!NetworkUtil.isConnected(requireContext())) {
            Toast.makeText(getContext(), R.string.sin_internet, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!esPokemonPropio(item.getNombre())) {
            Toast.makeText(getContext(), R.string.pertenece_otro, Toast.LENGTH_SHORT).show();
            return;
        }

        if (item.getEntrenador() != null && !item.getEntrenador().trim().isEmpty()) {
            Toast.makeText(getContext(), R.string.pertenece_otro, Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            PokemonEntity existente = db.pokemonDao()
                    .getByNombreAndOrigen(item.getNombre(), "LOCAL");

            if (existente != null) {
                mainHandler.post(() ->
                        Toast.makeText(getContext(), R.string.ya_capturado, Toast.LENGTH_SHORT).show());
                return;
            }

            PokemonEntity entity = new PokemonEntity(
                    item.getNombre(),
                    item.getSpriteUrl(),
                    item.getHp(),
                    item.getAtaque(),
                    item.getDefensa(),
                    item.getSpAtk(),
                    item.getSpDef(),
                    item.getSpeed(),
                    "LOCAL",
                    item.getCryUrl()
            );
            db.pokemonDao().insert(entity);

            mainHandler.post(() ->
                    Toast.makeText(getContext(), R.string.capturado_exito, Toast.LENGTH_SHORT).show());
        });
    }

    private void mostrarCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        if (cargando) {
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.GONE);
        }
    }

    private void mostrarError(String mensaje) {
        mostrarCargando(false);
        tvEmpty.setVisibility(View.VISIBLE);
        listView.setVisibility(View.GONE);
        tvEmpty.setText(mensaje);
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
        executor.shutdown();
    }
}
