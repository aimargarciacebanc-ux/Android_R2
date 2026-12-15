package com.alumno.decasport;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface PartnerDao {
    @Query("SELECT * FROM partners ORDER BY nombre")
    LiveData<List<Partner>> observarTodos();

    @Query("SELECT * FROM partners WHERE idRemoto = :idRemoto LIMIT 1")
    Partner buscarPorIdRemoto(int idRemoto);

    @Insert long insertar(Partner p);
    @Update void actualizar(Partner p);
}