package cl.figueroa.pokhunterfigueroa;

import com.google.gson.annotations.SerializedName;

public class PokemonDocente {

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("hp")
    private int hp;

    @SerializedName("ataque")
    private int ataque;

    @SerializedName("defensa")
    private int defensa;

    @SerializedName("sp_atk")
    private Integer spAtk;

    @SerializedName("sp_def")
    private Integer spDef;

    @SerializedName("speed")
    private Integer speed;

    @SerializedName("entrenador")
    private String entrenador;

    public PokemonDocente() {}

    public PokemonDocente(String nombre, int hp, int ataque, int defensa, String entrenador) {
        this(nombre, hp, ataque, defensa, null, null, null, entrenador);
    }

    public PokemonDocente(String nombre, int hp, int ataque, int defensa,
                          Integer spAtk, Integer spDef, Integer speed,
                          String entrenador) {
        this.nombre = nombre;
        this.hp = hp;
        this.ataque = ataque;
        this.defensa = defensa;
        this.spAtk = spAtk;
        this.spDef = spDef;
        this.speed = speed;
        this.entrenador = entrenador;
    }

    public String getNombre() { return nombre; }
    public int getHp() { return hp; }
    public int getAtaque() { return ataque; }
    public int getDefensa() { return defensa; }
    public Integer getSpAtk() { return spAtk; }
    public Integer getSpDef() { return spDef; }
    public Integer getSpeed() { return speed; }
    public String getEntrenador() { return entrenador; }
}
