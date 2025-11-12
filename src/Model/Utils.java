package Model;

import javafx.scene.effect.Light.Point;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class Utils {
    
    private static final Utils INSTANCE = new Utils();

    private Utils(){}; // singleton
    public static Utils getInstance(){
        return INSTANCE;
    }

    public static boolean PointIsInPane( double mouseX , double mouseY , Pane p ){

        double px1 = 100 * ( (GridPane) p.getParent()).getColumnIndex(p);
        double py1 = 100 * ( (GridPane) p.getParent()).getRowIndex(p);
        double px2 = px1 + Math.round(p.getBoundsInParent().getWidth()/100.0) * 100;
        double py2 = py1 + Math.round(p.getBoundsInParent().getHeight()/100.0) * 100;

        if( mouseX >= px1 && mouseX <= px2 && mouseY >= py1 && mouseY <= py2 ){
            return true;
        }
        return false;
    }

    public static void setPaneSize( Pane p , int w , int h ){
        p.setMinSize(w,h);
        p.setPrefSize(w,h);
        p.setMaxSize(w,h);
    }

    public static boolean PaneIsOverlapping( Pane a, Pane b){

        Bounds A = a.localToScene(a.getBoundsInLocal());
        Bounds B = b.localToScene(b.getBoundsInLocal());

        if ((A.getMinX() < B.getMinX()+B.getWidth()) && (A.getMinX()+A.getWidth() > B.getMinX())) {
            // overlap horizontally, now check vertical
            if ((A.getMinY() < B.getMinY()+B.getHeight()) && (A.getMinY()+A.getHeight() > B.getMinY())) {
                // overlap also vertically
                return true;
            }
        }
        return false;
    }

    public static String toHexString(Color color) {
        int r = ((int) Math.round(color.getRed()     * 255)) << 24;
        int g = ((int) Math.round(color.getGreen()   * 255)) << 16;
        int b = ((int) Math.round(color.getBlue()    * 255)) << 8;
        int a = ((int) Math.round(color.getOpacity() * 255));
        return String.format("#%08X", (r + g + b + a));
    }

    public static Color fromHexString(String hex) {
        // clean # caracter
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
    
        // in case without A in RGBA
        if (hex.length() == 6) {
            hex += "FF";
        }
    
        if (hex.length() != 8) {
            throw new IllegalArgumentException("Invalid color hex string: " + hex);
        }
    
        int r = Integer.valueOf(hex.substring(0, 2), 16);
        int g = Integer.valueOf(hex.substring(2, 4), 16);
        int b = Integer.valueOf(hex.substring(4, 6), 16);
        int a = Integer.valueOf(hex.substring(6, 8), 16);
    
        return Color.rgb(r, g, b, a / 255.0);
    }

    public static boolean isValidExpression(String expr) {
        try {
            Expression e = new ExpressionBuilder(expr).build();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static Double toDouble(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return null;
    }

    public static boolean PointIsInPolygon( Point2D[] polygone, Point2D point ){

        int n = polygone.length;
        boolean result = false;

        for( int i = 0 ; i < n ; i++ ){
            int j = (i + 1) % n; // to return to 0

            if( (point.getY() < polygone[i].getY()) != (point.getY() < polygone[j].getY()) && 
            point.getX() < ( polygone[i].getX() + ((point.getY() - polygone[i].getY())/(polygone[j].getY() - polygone[i].getY()))*(polygone[j].getX() - polygone[i].getX()) ) ){

                result = !result;
            }
        }

        return result;
    }

    public static double constrain(double value, double min, double max) {
        if (value < min) {
            return min;
        } else if (value > max) {
            return max;
        } else {
            return value;
        }
    }

}
