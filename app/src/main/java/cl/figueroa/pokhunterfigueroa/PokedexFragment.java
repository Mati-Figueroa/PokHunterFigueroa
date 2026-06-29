package cl.figueroa.pokhunterfigueroa;

import android.app.AlertDialog;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PokedexFragment extends Fragment
        implements PokedexAdapter.OnSonidoListener, PokedexAdapter.OnStatsListener {

    private Spinner spinnerFiltro;
    private ListView listView;
    private TextView tvEmpty;

    private List<PokemonItem> pokemonItems;
    private PokedexAdapter adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private MediaPlayer mediaPlayer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pokedex, container, false);

        spinnerFiltro = view.findViewById(R.id.spinner_filtro);
        listView = view.findViewById(R.id.listview_pokedex);
        tvEmpty = view.findViewById(R.id.tv_empty_pokedex);

        pokemonItems = new ArrayList<>();
        adapter = new PokedexAdapter(requireContext(), pokemonItems, this, this);
        listView.setAdapter(adapter);

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                cargarPokedex(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        spinnerFiltro.setSelection(1);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPokedex(spinnerFiltro.getSelectedItemPosition());
    }

    private void cargarPokedex(int filtroPosicion) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            List<PokemonEntity> entities;

            switch (filtroPosicion) {
                case 1:
                    entities = db.pokemonDao().getByOrigen("LOCAL");
                    break;
                case 2:
                    entities = db.pokemonDao().getByOrigen("MUNDO_LIBRE");
                    break;
                default:
                    entities = db.pokemonDao().getAll();
                    break;
            }

            List<PokemonItem> items = new ArrayList<>();
            if (entities != null) {
                for (PokemonEntity e : entities) {
                    items.add(new PokemonItem(
                            e.getNombre(),
                            e.getSpriteUrl(),
                            e.getCryUrl(),
                            e.getHp(),
                            e.getAtaque(),
                            e.getDefensa(),
                            e.getSpAtk(),
                            e.getSpDef(),
                            e.getSpeed(),
                            null,
                            e.getOrigen()
                    ));
                }
            }

            mainHandler.post(() -> {
                pokemonItems.clear();
                pokemonItems.addAll(items);
                adapter.notifyDataSetChanged();

                if (items.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    listView.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    @Override
    public void onSonido(PokemonItem item) {
        String cryUrl = item.getCryUrl();
        if (cryUrl == null || cryUrl.isEmpty()) {
            Toast.makeText(getContext(), "Este pok\u00e9mon no tiene sonido disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!NetworkUtil.isConnected(requireContext())) {
            Toast.makeText(getContext(), R.string.sin_internet, Toast.LENGTH_SHORT).show();
            return;
        }

        // Liberar MediaPlayer anterior si existe
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(cryUrl);
            mediaPlayer.setOnPreparedListener(mp -> mp.start());
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(getContext(), "Error al reproducir sonido", Toast.LENGTH_SHORT).show();
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            Toast.makeText(getContext(), "Error al cargar sonido: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onStats(PokemonItem item) {
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.ps)).append(": ").append(item.getHp()).append("\n");
        sb.append(getString(R.string.ataque)).append(": ").append(item.getAtaque()).append("\n");
        sb.append(getString(R.string.defensa)).append(": ").append(item.getDefensa());
        if (item.getSpAtk() != null) {
            sb.append("\n").append(getString(R.string.sp_atk)).append(": ").append(item.getSpAtk());
        }
        if (item.getSpDef() != null) {
            sb.append("\n").append(getString(R.string.sp_def)).append(": ").append(item.getSpDef());
        }
        if (item.getSpeed() != null) {
            sb.append("\n").append(getString(R.string.vel)).append(": ").append(item.getSpeed());
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(String.format(getString(R.string.stats_title), item.getNombre()))
                .setMessage(sb.toString())
                .setPositiveButton("Cerrar", null)
                .show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
