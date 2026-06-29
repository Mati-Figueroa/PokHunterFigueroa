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

public class CapturaAdapter extends ArrayAdapter<PokemonItem> {

    private final OnCapturarListener listener;

    public interface OnCapturarListener {
        void onCapturar(PokemonItem item, int position);
    }

    public CapturaAdapter(Context context, List<PokemonItem> items, OnCapturarListener listener) {
        super(context, 0, items);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_pokemon_captura, parent, false);
        }

        PokemonItem item = getItem(position);

        ImageView ivSprite = convertView.findViewById(R.id.iv_sprite);
        TextView tvNombre = convertView.findViewById(R.id.tv_nombre);
        Button btnCapturar = convertView.findViewById(R.id.btn_capturar);

        tvNombre.setText(item.getNombre() != null ? item.getNombre() : "???");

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

        if (item.isCaptured()) {
            btnCapturar.setEnabled(false);
            btnCapturar.setText(R.string.capturado_btn);
        } else {
            btnCapturar.setEnabled(true);
            btnCapturar.setText(R.string.btn_capturar);
        }

        btnCapturar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCapturar(item, position);
            }
        });

        return convertView;
    }
}
