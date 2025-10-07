import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Evento {
    private String descricao;
    private String local;
    private ZonedDateTime data;
    private ZonedDateTime dataCadastro;

    public Evento(String descricao, String local, ZonedDateTime data) {
        this.descricao = descricao;
        this.local = local;
        this.data = data;
        this.dataCadastro = ZonedDateTime.now();
    }

    public String getDescricao() {
        return descricao;
    }

    public String toString(ZoneId fusoHorario) {
        ZonedDateTime dataNoFuso = this.data.withZoneSameInstant(fusoHorario);
        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm:ss z");

        return String.format(
                "Evento: %s | Local: %s | Data: %s",
                this.descricao,
                this.local,
                formatador.format(dataNoFuso)
        );
    }

    @Override
    public String toString() {
        return this.toString(this.dataCadastro.getZone());
    }
}