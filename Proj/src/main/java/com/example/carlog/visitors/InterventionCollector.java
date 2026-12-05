package com.example.carlog.visitors;

import com.example.carlog.dto.InterventionRow;
import com.example.carlog.model.*;

import java.util.ArrayList;
import java.util.List;

/** Visitor that flattens the tree into a list of interventions (with cost and km). */
public class InterventionCollector implements Visitor {
    private final List<Row> rows = new ArrayList<>();
    private String currentSystem;
    private Row currentRow;

    @Override
    public void visit(Car car) {
    }

    @Override
    public void visit(CarSystem system) {
        currentSystem = system.getName();
    }

    @Override
    public void visit(Intervention intervention) {
        currentRow = new Row(intervention, currentSystem);
        rows.add(currentRow);
    }

    @Override
    public void visit(Note note) {
    }

    @Override
    public void visit(Photo photo) {
    }

    @Override
    public void visit(Part part) {
        if (currentRow != null) {
            currentRow.cost += part.getCost();
        }
    }

    @Override
    public void visit(Mileage mileage) {
        if (currentRow != null) {
            currentRow.km = mileage.getKm();
        }
    }

    public List<InterventionRow> getRows() {
        List<InterventionRow> result = new ArrayList<>();
        for (Row r : rows) {
            result.add(new InterventionRow(r.intervention.getId(), r.system, r.intervention.getName(),
                    r.intervention.getPerformedOn(), r.intervention.getKind(), r.cost, r.km));
        }
        return result;
    }

    private static class Row {
        private final Intervention intervention;
        private final String system;
        private double cost;
        private Integer km;

        Row(Intervention intervention, String system) {
            this.intervention = intervention;
            this.system = system;
        }
    }
}
