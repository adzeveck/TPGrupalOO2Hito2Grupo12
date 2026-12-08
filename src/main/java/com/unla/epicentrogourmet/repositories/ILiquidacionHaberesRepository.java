package com.unla.epicentrogourmet.repositories;


import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.unla.epicentrogourmet.entities.LiquidacionHaberes;

@Repository
public interface ILiquidacionHaberesRepository extends JpaRepository<LiquidacionHaberes, Integer> {

    // Último tramo ya liquidado del empleado: el próximo período arranca al día siguiente
    Optional<LiquidacionHaberes> findFirstByEmpleadoIdOrderByHastaDesc(Integer empleadoId);

    // Las liquidaciones cerradas de un empleado (por su usuario), la más reciente primero
    List<LiquidacionHaberes> findByEmpleadoUsuarioUsernameOrderByHastaDesc(String username);

    // Una liquidación cerrada, pero solo si es de ese empleado
    Optional<LiquidacionHaberes> findByIdAndEmpleadoUsuarioUsername(Integer id, String username);

    // Las liquidaciones cerradas de una unidad: el tramo más reciente primero, y por apellido
    List<LiquidacionHaberes> findByUnidadIdOrderByHastaDescEmpleadoApellidoAsc(Integer unidadId);

    // Una liquidación cerrada, pero solo si es de esa unidad
    Optional<LiquidacionHaberes> findByIdAndUnidadId(Integer id, Integer unidadId);

    // Suma de lo ya liquidado (pagado) al empleado. Es null si todavía no tiene ninguna
    @Query("SELECT SUM(l.total) FROM LiquidacionHaberes l WHERE l.empleado.id = :empleadoId")
    BigDecimal sumarTotalPorEmpleado(@Param("empleadoId") Integer empleadoId);


    // Buscador de la API: las liquidaciones cerradas de una unidad, con paginación. Empleado, fechas y puesto son
    // filtros opcionales: un parámetro null no filtra (el puesto llega "" si no se filtra). "fecha" es el día en
    // que se cerró la liquidación
    @Query(
            value = "SELECT l FROM LiquidacionHaberes l " +
                    "WHERE l.unidad.id = :unidadId " +
                    "AND (:empleadoId IS NULL OR l.empleado.id = :empleadoId) " +
                    "AND (:desde IS NULL OR l.fecha >= :desde) " +
                    "AND (:hasta IS NULL OR l.fecha <= :hasta) " +
                    "AND LOWER(l.puesto) LIKE LOWER(CONCAT('%', :puesto, '%'))",
            countQuery = "SELECT COUNT(l) FROM LiquidacionHaberes l " +
                    "WHERE l.unidad.id = :unidadId " +
                    "AND (:empleadoId IS NULL OR l.empleado.id = :empleadoId) " +
                    "AND (:desde IS NULL OR l.fecha >= :desde) " +
                    "AND (:hasta IS NULL OR l.fecha <= :hasta) " +
                    "AND LOWER(l.puesto) LIKE LOWER(CONCAT('%', :puesto, '%'))")
    Page<LiquidacionHaberes> buscarDeUnidad(
            @Param("unidadId") Integer unidadId,
            @Param("empleadoId") Integer empleadoId,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("puesto") String puesto,
            Pageable pageable);
}
