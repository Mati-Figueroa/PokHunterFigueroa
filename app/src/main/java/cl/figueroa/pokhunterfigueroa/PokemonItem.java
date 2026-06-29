package cl.figueroa.pokhunterfigueroa;

public class PokemonItem {

    private String nombre;
    private String spriteUrl;
    private String cryUrl;
    private int hp;
    private int ataque;
    private int defensa;
    private Integer spAtk;
    private Integer spDef;
    private Integer speed;
    private String entrenador;
    private String origen;
    private boolean captured;

    public PokemonItem(String nombre, String spriteUrl, String cryUrl,
                       int hp, int ataque, int defensa,
                       String entrenador, String origen) {
        this(nombre, spriteUrl, cryUrl, hp, ataque, defensa, null, null, null, entrenador, origen);
    }

    public PokemonItem(String nombre, String spriteUrl, String cryUrl,
                       int hp, int ataque, int defensa,
                       Integer spAtk, Integer spDef, Integer speed,
                       String entrenador, String origen) {
        this.nombre = nombre;
        this.spriteUrl = spriteUrl;
        this.cryUrl = cryUrl;
        this.hp = hp;
        this.ataque = ataque;
        this.defensa = defensa;
        this.spAtk = spAtk;
        this.spDef = spDef;
        this.speed = speed;
        this.entrenador = entrenador;
        this.origen = origen;
    }

    public String getNombre() { return nombre; }
    public String getSpriteUrl() { return spriteUrl; }
    public String getCryUrl() { return cryUrl; }
    public int getHp() { return hp; }
    public int getAtaque() { return ataque; }
    public int getDefensa() { return defensa; }
    public Integer getSpAtk() { return spAtk; }
    public Integer getSpDef() { return spDef; }
    public Integer getSpeed() { return speed; }
    public String getEntrenador() { return entrenador; }
    public String getOrigen() { return origen; }
    public boolean isCaptured() { return captured; }
    public void setCaptured(boolean captured) { this.captured = captured; }
}
