package lhm.model;

import lhm.util.Rules;
import java.util.List;

public class Surgeon extends Practitioner {
    private final List<String> operationTypes;

    public Surgeon(String staffId, String name, List<String> operationTypes) {
        super(staffId, name, "Surgery");
        this.operationTypes = List.copyOf(operationTypes);
    }

    public String doOperation(String type) {
        Rules.require(operationTypes.contains(type), "Surgeon does not perform: " + type);
        return getName() + " performs " + type;
    }
}
