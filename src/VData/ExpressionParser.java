package VData;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import java.util.*;
import java.util.regex.*;

import Model.Model;
import Model.Utils;
import javafx.collections.ObservableList;

public class ExpressionParser {

    private static final Set<String> FUNCTIONS = Set.of(
        "sin", "cos", "tan", "log", "ln", "sqrt", "abs", "exp", "pow", "floor", "ceil", "round","atan2"
    );


    // extract variable name
    public static Set<String> extractVariables(String expression) {
        Set<String> variables = new HashSet<>();
        Pattern pattern = Pattern.compile("[a-zA-Z]\\w*");
        Matcher matcher = pattern.matcher(expression);

        while (matcher.find()) {
            String token = matcher.group();
            if (!FUNCTIONS.contains(token)) {
                variables.add(token);
            }
        }
        return variables;
    }

    // get values from vdata
    public static Map<String, Double> getValidVariables(Set<String> extractedVariables) {
        Map<String, Double> validVariables = new HashMap<>();
        ObservableList<VData> vDataList = Model.getVDataList(); 

        for (VData vData : vDataList) {
            String varName = vData.getName(); 
            if (extractedVariables.contains(varName)) {
                validVariables.put(varName, (Double) vData.getValue());
            }
        }
        return validVariables;
    }

    
    public static Expression buildExpression(VData vdata) {
        // extract variable name
        Set<String> extractedVariables = extractVariables(vdata.getExpression());
        extractedVariables.add("x");
        
        // verify if variable are defined as vdata
        Map<String, Double> validVariables = getValidVariables(extractedVariables);
        validVariables.put("x", Utils.toDouble( vdata.getRealValue() ) );

        if (validVariables.isEmpty()) {
            return null;
        }

        Expression expression = null;
        try {
            expression = new ExpressionBuilder(vdata.getExpression()).variables(validVariables.keySet()).build();
        } catch (Exception e) {
        }

        return expression;
    }

    public static Double evaluateExpression(VData vdata) {
        if (vdata.getExpressionObj() == null) {
            return null;
        }
        
        try {
            Set<String> extractedVariables = extractVariables(vdata.getExpression());
            extractedVariables.add("x");

            Map<String, Double> validVariables = getValidVariables(extractedVariables);

            validVariables.put("x", Utils.toDouble( vdata.getRealValue() ) );

            for (Map.Entry<String, Double> entry : validVariables.entrySet()) {
                if( entry.getValue() == null ) continue;
                vdata.getExpressionObj().setVariable(entry.getKey(), entry.getValue());
                
            }

            return vdata.getExpressionObj().evaluate();
        } catch (Exception e) {
            System.out.println(e);
            // in case of errror return null
            return null;
        }
    }

}