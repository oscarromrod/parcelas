package com.daw.parcelas.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity(name = "sensors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{sensor.name.obligatorio}")
    @Size(max = 60, message = "{sensor.name.longitud}")
    @Column(nullable = false, length = 60)
    private String name;

    @NotBlank(message = "{sensor.model.obligatorio}")
    @Size(max = 60, message = "{sensor.model.longitud}")
    @Column(nullable = false, length = 60)
    private String model;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "{sensor.tipo.obligatorio}")
    @Column(nullable = false, name = "tipo_sensor")
    private TipoSensor tipo;

    @NotBlank(message = "{sensor.unidadMedida.obligatoria}")
    @Size(max = 60, message = "{sensor.unidadMedida.longitud}")
    @Column(nullable = false, name = "unidad_medida", length = 60)
    private String unidadMedida;

    @NotBlank(message = "{sensor.estado.obligatorio}")
    @Size(max = 60, message = "{sensor.estado.longitud}")
    @Column(nullable = false, length = 60)
    private String estado;

    @NotNull(message = "{sensor.latitud.obligatoria}")
    @DecimalMin(value = "-90.0", message = "{sensor.latitud.rango}")
    @DecimalMax(value = "90.0", message = "{sensor.latitud.rango}")
    private Double latitud;

    @NotNull(message = "{sensor.longitud.obligatoria}")
    @DecimalMin(value = "-180.0", message = "{sensor.longitud.rango}")
    @DecimalMax(value = "180.0", message = "{sensor.longitud.rango}")
    private Double longitud;

    @NotBlank(message = "{sensor.codigo.obligatorio}")
    @Size(max = 20, message = "{sensor.codigo.longitud}")
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @NotNull(message = "{sensor.fecha.obligatoria}")
    @PastOrPresent(message = "{sensor.fecha.futura}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_instalacion")
    private LocalDate fechaInstalacion;

    @NotNull(message = "{sensor.parcela.obligatoria}")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parcela_id", nullable = false)
    private Parcela parcela;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

}
