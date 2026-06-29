package cl.figueroa.pokhunterfigueroa;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class PokedexAdapter extends ArrayAdapter<PokemonItem> {

    private final OnSonidoListener sonidoListener;
    private final OnStatsListener statsListener;

    public interface OnSonidoListener {
        void onSonido(PokemonItem item);
    }

    public interface OnStatsListener {
        void onStats(PokemonItem item);
    }

    public PokedexAdapter(Context context, List<PokemonItem> items,
                          OnSonidoListener sonidoListener,
                          OnStatsListener statsListener) {
        super(context, 0, items);
        this.sonidoListener = sonidoListener;
        this.statsListener = statsListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_pokemon_pokedex, parent, false);
        }

        PokemonItem item = getItem(position);

        ImageView ivSprite = convertView.findViewById(R.id.iv_sprite);
        TextView tvNombre = convertView.findViewById(R.id.tv_nombre);
        TextView tvOrigen = convertView.findViewById(R.id.tv_origen);
        Button btnSonido = convertView.findViewById(R.id.btn_sonido);
        Button btnStats = convertView.findViewById(R.id.btn_stats);

        tvNombre.setText(item.getNombre() != null ? item.getNombre() : "???");

        String origen = item.getOrigen();
        if (origen != null) {
            if (origen.equals("LOCAL")) {
                tvOrigen.setText("Origen: Local");
            } else if (origen.equals("MUNDO_LIBRE")) {
                tvOrigen.setText("Origen: Mundo Libre");
            } else {
                tvOrigen.setText("Origen: " + origen);
            }
        } else {
            tvOrigen.setVisibility(View.GONE);
        }

        String spriteUrl = item.getSpriteUrl();
        if (spriteUrl != null && !spriteUrl.isEmpty()) {
            Glide.with(getContext())
                    .load(spriteUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .into(ivSprite);
        } else {
            ivSprite.setImageResource(R.drawable.logo);
        }

        btnSonido.setOnClickListener(v -> {
            if (sonidoListener != null) {
                sonidoListener.onSonido(item);
            }
        });

        btnStats.setOnClickListener(v -> {
            if (statsListener != null) {
                statsListener.onStats(item);
            }
        });

        return convertView;
    }
}
