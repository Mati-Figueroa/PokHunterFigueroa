package cl.figueroa.pokhunterfigueroa;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "pokemones")
public class PokemonEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombre;

    private String spriteUrl;

    private int hp;

    private int ataque;

    private int defensa;

    private Integer spAtk;

    private Integer spDef;

    private Integer speed;

    private String origen;

    private String cryUrl;

    @Ignore
    public PokemonEntity(String nombre, String spriteUrl, int hp, int ataque, int defensa, String origen, String cryUrl) {
        this(nombre, spriteUrl, hp, ataque, defensa, null, null, null, origen, cryUrl);
    }

    public PokemonEntity(String nombre, String spriteUrl, int hp, int ataque, int defensa,
                         Integer spAtk, Integer spDef, Integer speed,
                         String origen, String cryUrl) {
        this.nombre = nombre;
        this.spriteUrl = spriteUrl;
        this.hp = hp;
        this.ataque = ataque;
        this.defensa = defensa;
        this.spAtk = spAtk;
        this.spDef = spDef;
        this.speed = speed;
        this.origen = origen;
        this.cryUrl = cryUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getSpriteUrl() { return spriteUrl; }
    public void setSpriteUrl(String spriteUrl) { this.spriteUrl = spriteUrl; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }

    public int getAtaque() { return ataque; }
    public void setAtaque(int ataque) { this.ataque = ataque; }

    public int getDefensa() { return defensa; }
    public void setDefensa(int defensa) { this.defensa = defensa; }

    public Integer getSpAtk() { return spAtk; }
    public void setSpAtk(Integer spAtk) { this.spAtk = spAtk; }

    public Integer getSpDef() { return spDef; }
    public void setSpDef(Integer spDef) { this.spDef = spDef; }

    public Integer getSpeed() { return speed; }
    public void setSpeed(Integer speed) { this.speed = speed; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public String getCryUrl() { return cryUrl; }
    public void setCryUrl(String cryUrl) { this.cryUrl = cryUrl; }
}
