package com.unla.epicentrogourmet.repositories;

import java.util.Optional;
import java.util.List;

import java.math.BigDecimal;

import com.unla.epicentrogourmet.dtos.api.UnidadRespuestaDTO;
import com.unla.epicentrogourmet.enums.TipoUnidad;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.unla.epicentrogourmet.entities.UnidadDeVenta;

// Un solo repositorio para toda la jerarquía: devuelve FoodTruck y PuestoDesarmable
@Repository("unidadDeVentaRepository")
public interface IUnidadDeVentaRepository extends JpaRepository<UnidadDeVenta, Integer> {

	boolean existsByCodigo(String codigo);

	// La unidad del responsable logueado, con su festival cargado para mostrar el canon sin lazy loading
	@Query("SELECT u FROM UnidadDeVenta u JOIN FETCH u.festival WHERE u.responsable.username = :username")
	Optional<UnidadDeVenta> findByResponsableUsername(@Param("username") String username);

	// La unidad donde trabaja un empleado no necesita consulta: es personal.getUnidad()

	// Búsqueda del admin para la API: cada filtro es opcional (si llega null, esa condición no filtra).
	// JOIN FETCH trae festival, costo y responsable en la misma consulta: el DTO los usa para el canon
	@Query("SELECT u FROM UnidadDeVenta u JOIN FETCH u.festival f JOIN FETCH f.costo JOIN FETCH u.responsable "
			+ "WHERE (:festivalId IS NULL OR f.id = :festivalId) "
			+ "AND (:tipo IS NULL OR TYPE(u) = :tipo) "
			+ "AND (:superficieMin IS NULL OR u.superficie >= :superficieMin) "
			+ "AND (:nombre IS NULL OR LOWER(u.nombreComercial) LIKE LOWER(CONCAT('%', :nombre, '%'))) "
			+ "ORDER BY f.fechaInicio, u.nombreComercial")
	List<UnidadDeVenta> buscar(@Param("festivalId") Integer festivalId,
							   @Param("tipo") Class<? extends UnidadDeVenta> tipo,
							   @Param("superficieMin") BigDecimal superficieMin,
							   @Param("nombre") String nombre);
}
