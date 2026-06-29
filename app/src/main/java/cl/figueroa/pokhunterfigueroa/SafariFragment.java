package cl.figueroa.pokhunterfigueroa;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SafariFragment extends Fragment implements CapturaAdapter.OnCapturarListener {

    private EditText etBuscar;
    private Button btnRecargar;
    private ListView listView;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private List<PokemonItem> pokemonItems;
    private CapturaAdapter adapter;
    private List<PokeApiService.PokemonResult> allPokemon;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Handler searchHandler = new Handler(Looper.getMainLooper());

    private final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    private final PokeApiService pokeApi = retrofit.create(PokeApiService.class);

    private boolean listLoaded;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_safari, container, false);

        etBuscar = view.findViewById(R.id.et_buscar_safari);
        btnRecargar = view.findViewById(R.id.btn_recargar_safari);
        listView = view.findViewById(R.id.listview_safari);
        progressBar = view.findViewById(R.id.progress_safari);
        tvEmpty = view.findViewById(R.id.tv_empty_safari);

        pokemonItems = new ArrayList<>();
        adapter = new CapturaAdapter(requireContext(), pokemonItems, this);
        listView.setAdapter(adapter);

        btnRecargar.setOnClickListener(v -> {
            etBuscar.setText("");
            cargarSafari();
        });

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacksAndMessages(null);
                searchHandler.postDelayed(() -> {
                    if (!isAdded()) return;
                    String query = s.toString().trim();
                    if (query.isEmpty()) {
                        cargarSafari();
                    } else {
                        buscarPokemonPorTexto(query);
                    }
                }, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (etBuscar.getText().toString().trim().isEmpty()) {
            cargarSafari();
        }
    }

    private void cargarSafari() {
        if (!NetworkUtil.isConnected(requireContext())) {
            tvEmpty.setText(R.string.sin_internet);
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            return;
        }

        mostrarCargando(true);

        executor.execute(() -> {
            Random rng = new Random();
            Set<Integer> ids = new HashSet<>();
            while (ids.size() < 20) {
                ids.add(rng.nextInt(1025) + 1);
            }

            List<PokemonItem> items = new ArrayList<>();

            for (int pokemonId : ids) {
                try {
                    Response<PokeApiService.PokemonDetailResponse> response =
                            pokeApi.getPokemonDetail(pokemonId).execute();

                    if (response.isSuccessful()) {
                        PokeApiService.PokemonDetailResponse detail = response.body();
                        if (detail != null) {
                            String spriteUrl = detail.sprites != null ? detail.sprites.front_default : null;
                            String cryUrl = detail.cries != null ? detail.cries.latest : null;

                            int hp = 0, ataque = 0, defensa = 0;
                            Integer spAtk = null, spDef = null, speed = null;
                            if (detail.stats != null) {
                                for (PokeApiService.StatSlot slot : detail.stats) {
                                    String statName = slot.stat != null ? slot.stat.name : "";
                                    switch (statName) {
                                        case "hp": hp = slot.base_stat; break;
                                        case "attack": ataque = slot.base_stat; break;
                                        case "defense": defensa = slot.base_stat; break;
                                        case "special-attack": spAtk = slot.base_stat; break;
                                        case "special-defense": spDef = slot.base_stat; break;
                                        case "speed": speed = slot.base_stat; break;
                                    }
                                }
                            }

                            String nombre = detail.name != null
                                    ? detail.name.substring(0, 1).toUpperCase() + detail.name.substring(1)
                                    : "???";

                            items.add(new PokemonItem(
                                    nombre, spriteUrl, cryUrl,
                                    hp, ataque, defensa,
                                    spAtk, spDef, speed,
                                    null, "MUNDO_LIBRE"
                            ));
                        }
                    } else if (response.errorBody() != null) {
                        response.errorBody().close();
                    }
                } catch (Exception ignored) {
                }
            }

            mainHandler.post(() -> {
                if (!isAdded()) return;
                pokemonItems.clear();
                pokemonItems.addAll(items);
                adapter.notifyDataSetChanged();
                mostrarCargando(false);

                if (items.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                    tvEmpty.setText("No se pudieron cargar los pok\u00e9mon");
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    listView.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private void cargarListaPokemon() {
        try {
            Response<PokeApiService.PokemonListResponse> response =
                    pokeApi.getPokemonList(100000).execute();

            if (response.isSuccessful() && response.body() != null) {
                allPokemon = response.body().results;
                listLoaded = true;
            }
        } catch (Exception ignored) {
        }
    }

    private void buscarPokemonPorTexto(String query) {
        if (!NetworkUtil.isConnected(requireContext())) {
            mainHandler.post(() -> {
                tvEmpty.setText(R.string.sin_internet);
                tvEmpty.setVisibility(View.VISIBLE);
                listView.setVisibility(View.GONE);
            });
            return;
        }

        mainHandler.post(() -> mostrarCargando(true));

        executor.execute(() -> {
            if (!listLoaded) {
                cargarListaPokemon();
            }

            if (allPokemon == null) {
                mainHandler.post(() -> {
                    if (!isAdded()) return;
                    mostrarCargando(false);
                    tvEmpty.setText("Error al cargar la lista de pok\u00e9mon");
                    tvEmpty.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                });
                return;
            }

            String lowerQuery = query.toLowerCase();
            List<PokeApiService.PokemonResult> coincidencias = new ArrayList<>();

            for (PokeApiService.PokemonResult p : allPokemon) {
                if (p.name.contains(lowerQuery)) {
                    coincidencias.add(p);
                    if (coincidencias.size() >= 20) break;
                }
            }

            if (coincidencias.isEmpty()) {
                mainHandler.post(() -> {
                    if (!isAdded()) return;
                    pokemonItems.clear();
                    adapter.notifyDataSetChanged();
                    mostrarCargando(false);
                    tvEmpty.setText("No se encontraron pok\u00e9mon con \"" + query + "\"");
                    tvEmpty.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                });
                return;
            }

            List<PokemonItem> items = new ArrayList<>();

            for (PokeApiService.PokemonResult p : coincidencias) {
                try {
                    int id = p.getIdFromUrl();
                    Response<PokeApiService.PokemonDetailResponse> response =
                            pokeApi.getPokemonDetail(id).execute();

                    if (response.isSuccessful()) {
                        PokeApiService.PokemonDetailResponse detail = response.body();
                        if (detail != null) {
                            String spriteUrl = detail.sprites != null ? detail.sprites.front_default : null;
                            String cryUrl = detail.cries != null ? detail.cries.latest : null;

                            int hp = 0, ataque = 0, defensa = 0;
                            Integer spAtk = null, spDef = null, speed = null;
                            if (detail.stats != null) {
                                for (PokeApiService.StatSlot slot : detail.stats) {
                                    String statName = slot.stat != null ? slot.stat.name : "";
                                    switch (statName) {
                                        case "hp": hp = slot.base_stat; break;
                                        case "attack": ataque = slot.base_stat; break;
                                        case "defense": defensa = slot.base_stat; break;
                                        case "special-attack": spAtk = slot.base_stat; break;
                                        case "special-defense": spDef = slot.base_stat; break;
                                        case "speed": speed = slot.base_stat; break;
                                    }
                                }
                            }

                            String nombre = detail.name != null
                                    ? detail.name.substring(0, 1).toUpperCase() + detail.name.substring(1)
                                    : "???";

                            items.add(new PokemonItem(
                                    nombre, spriteUrl, cryUrl,
                                    hp, ataque, defensa,
                                    spAtk, spDef, speed,
                                    null, "MUNDO_LIBRE"
                            ));
                        }
                    } else if (response.errorBody() != null) {
                        response.errorBody().close();
                    }
                } catch (Exception ignored) {
                }
            }

            mainHandler.post(() -> {
                if (!isAdded()) return;
                pokemonItems.clear();
                pokemonItems.addAll(items);
                adapter.notifyDataSetChanged();
                mostrarCargando(false);

                if (items.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                    tvEmpty.setText("No se pudieron cargar los resultados");
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    listView.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    @Override
    public void onCapturar(PokemonItem item, int position) {
        if (!NetworkUtil.isConnected(requireContext())) {
            return;
        }

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            PokemonEntity existente = db.pokemonDao()
                    .getByNombreAndOrigen(item.getNombre(), "MUNDO_LIBRE");

            if (existente != null) {
                mainHandler.post(() -> {
                    if (!isAdded()) return;
                    item.setCaptured(true);
                    adapter.notifyDataSetChanged();
                });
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
                    "MUNDO_LIBRE",
                    item.getCryUrl()
            );
            db.pokemonDao().insert(entity);

            mainHandler.post(() -> {
                if (!isAdded()) return;
                item.setCaptured(true);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void mostrarCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnRecargar.setEnabled(!cargando);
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
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        searchHandler.removeCallbacksAndMessages(null);
        executor.shutdown();
    }
}
