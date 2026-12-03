package com.meermed.app.data.local;

import androidx.room.Embedded;
import androidx.room.Relation;

public class HistorialConMedicamento {

    @Embedded
    public HistorialTomaEntity historialToma;

    @Relation(
        parentColumn = "medicamento_id",
        entityColumn = "id"
    )
    public MedicamentoEntity medicamento;
}
