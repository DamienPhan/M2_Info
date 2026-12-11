package fr.utln.logic.propositional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VariableSet {
    private final Map<String, Var> variables;

    public VariableSet() {
        this.variables = new LinkedHashMap<>();
    }

    public VariableSet(Map<String, Var> variables) {
        this.variables = new LinkedHashMap<>(variables);
    }

    public boolean addVariable(String name){
        if (variables.containsKey(name)){
            return false;
        }
        variables.put(name, new VarImpl(name));
        return true;
    }

    public boolean addVariable(Var var){
        return variables.putIfAbsent(var.getName(), var) == null;
    }

    public Var removeVariable(String name){
        return variables.remove(name);
    }

    public Var getVariable(String name){
        return variables.get(name);
    }

    public void clearVariable(){
        variables.clear();
    }

    public Var getOrAddVariable(String name){
        return variables.computeIfAbsent(name, VarImpl::new);
    }

    public Collection<Var> getVariables(){
        return Collections.unmodifiableCollection(variables.values());
    }

    public int size(){
        return variables.size();
    }

    /**
     * Retourne les 2^n interprétations possibles des n variables de l'ensemble.
     */
    public List<Interpretation> getInterpretations(){
        List<Var> vars = new ArrayList<>(variables.values());
        int n = vars.size();
        if (n >= Integer.SIZE - 1) {
            throw new IllegalStateException("Too many variables: " + n);
        }
        List<Interpretation> result = new ArrayList<>(1 << n);
        for (int mask = 0; mask < (1 << n); mask++) {
            Interpretation interpretation = new Interpretation();
            for (int i = 0; i < n; i++) {
                // la première variable correspond au bit de poids fort
                interpretation.set(vars.get(i), ((mask >> (n - 1 - i)) & 1) == 1);
            }
            result.add(interpretation);
        }
        return result;
    }

    @Override
    public String toString(){
        return variables.keySet().toString();
    }
}
