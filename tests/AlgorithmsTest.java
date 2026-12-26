import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.Program;
import com.heroes_task.programs.*;
import java.util.*;

public class AlgorithmsTest {
    private static int passed;

    public static void main(String[] args) throws InterruptedException {
        generate();
        suitable();
        path();
        battle();
        System.out.println("ALL CHECKS PASSED: " + passed);
    }

    private static Unit unit(String name, String type, int hp, int attack, int cost, int x, int y) {
        return new Unit(name, type, hp, attack, cost, "melee", new HashMap<>(), new HashMap<>(), x, y);
    }

    private static void check(boolean value, String test) {
        if (!value) throw new AssertionError(test);
        passed++;
        System.out.println("PASS " + test);
    }

    private static void generate() {
        GeneratePresetImpl g = new GeneratePresetImpl();
        Unit first = unit("a","archer",8,10,5,0,0);
        Unit second = unit("b","knight",20,10,10,0,0);
        Unit equal = unit("c","sword",20,10,5,0,0);
        List<Unit> types = List.of(first, second, equal);
        Army a = g.generate(types, 75);
        check(a.getPoints() == 75 && a.getUnits().size() == 15, "generate budget");
        check(a.getUnits().get(0).getUnitType().equals("sword"), "generate health ratio tie break");
        check(a.getUnits().stream().filter(u->u.getUnitType().equals("sword")).count()==11, "generate type limit");
        check(a.getUnits().stream().map(Unit::getName).distinct().count()==a.getUnits().size(), "generate unique names");
        check(a.getUnits().stream().map(u->u.getxCoordinate()+":"+u.getyCoordinate()).distinct().count()==a.getUnits().size(), "generate unique cells");
        check(a.getUnits().stream().noneMatch(u->u==first || u==second || u==equal), "generate fresh instances");
        check(g.generate(types, 4).getUnits().isEmpty(), "generate unaffordable");
        check(g.generate(types, 0).getPoints()==0 && g.generate(List.of(),100).getUnits().isEmpty(), "generate empty");
        check(g.generate(List.of(first,first),1000).getUnits().size()==11, "generate duplicate type");
        check(g.generate(List.of(unit("bad","bad",1,1,0,0,0)),100).getUnits().isEmpty(), "generate invalid cost");
        Army full = g.generate(types, 1000);
        check(full.getPoints()==full.getUnits().stream().mapToInt(Unit::getCost).sum(), "generate points sum");
    }

    private static void suitable() {
        SuitableForAttackUnitsFinderImpl f = new SuitableForAttackUnitsFinderImpl();
        Unit a = unit("a","x",1,1,1,0,1), b = unit("b","x",1,1,1,0,2),
                c = unit("c","x",1,1,1,0,4), d = unit("d","x",1,1,1,1,2);
        List<List<Unit>> rows = List.of(List.of(c,b,a),List.of(d),List.of());
        check(f.getSuitableUnits(rows,true).equals(List.of(c,a,d)), "targets left direction");
        check(f.getSuitableUnits(rows,false).equals(List.of(c,b,d)), "targets right direction");
        b.setAlive(false);
        check(f.getSuitableUnits(rows,false).equals(List.of(c,a,d)), "targets dead unit does not block");
        check(f.getSuitableUnits(List.of(List.of()),true).isEmpty(), "targets empty row");
        check(f.getSuitableUnits(List.of(List.of(b)),false).isEmpty(), "targets all dead");
    }

    private static void path() {
        UnitTargetPathFinderImpl f = new UnitTargetPathFinderImpl();
        Unit a = unit("a","x",1,1,1,0,0), b = unit("b","x",1,1,1,3,3);
        List<Edge> direct = f.getTargetPath(a,b,List.of(a,b));
        check(direct.size()==4 && direct.get(0).getX()==0 && direct.get(3).getY()==3, "path diagonal and endpoints");
        check(f.getTargetPath(a,a,List.of(a)).size()==1, "path same cell");
        Unit block = unit("b","x",1,1,1,1,1);
        List<Edge> detour = f.getTargetPath(a,b,List.of(a,b,block));
        check(detour.size()==5 && detour.stream().noneMatch(e->e.getX()==1 && e.getY()==1), "path obstacle detour");
        block.setAlive(false);
        check(f.getTargetPath(a,b,List.of(a,b,block)).size()==4, "path ignores dead");
        List<Unit> wall = new ArrayList<>();
        for (int y=0;y<21;y++) wall.add(unit("w"+y,"x",1,1,1,1,y));
        check(f.getTargetPath(a,b,wall).isEmpty(), "path unreachable");
        wall.get(10).setAlive(false);
        List<Edge> gap = f.getTargetPath(a,b,wall);
        check(!gap.isEmpty() && gap.stream().anyMatch(e->e.getX()==1 && e.getY()==10), "path wall gap");
        check(f.getTargetPath(a,unit("bad","x",1,1,1,27,0),List.of()).isEmpty(), "path invalid coordinate");
        Random random = new Random(17);
        boolean valid = true;
        for (int i=0;i<100;i++) {
            Unit t = unit("target","x",1,1,1,random.nextInt(27),random.nextInt(21));
            List<Edge> p = f.getTargetPath(a,t,List.of());
            if (p.size()!=1+Math.max(t.getxCoordinate(),t.getyCoordinate())) valid=false;
        }
        check(valid, "path random unobstructed optimality (100 cases)");
    }

    @FunctionalInterface interface Action { Unit attack(); }
    private static void program(Unit unit, Action action) {
        unit.setProgram(new Program(unit,null,null,null) {
            @Override public Unit attack() { return action.attack(); }
        });
    }
    private static Army army(Unit... units) { return new Army(new ArrayList<>(Arrays.asList(units))); }
    private static void battle() throws InterruptedException {
        SimulateBattleImpl s = new SimulateBattleImpl();
        List<String> moves = new ArrayList<>();
        s.setPrintBattleLog((u,t)->moves.add(u.getName()+":"+(t==null?"none":t.getName())));
        Unit p1=unit("p1","x",4,9,1,0,0), p2=unit("p2","x",4,3,1,0,1),
                c1=unit("c1","x",4,8,1,2,0), c2=unit("c2","x",4,1,1,2,1);
        program(p1,()->{c2.setAlive(false); return c2;});
        program(c1,()->{p1.setAlive(false);return p1;});
        program(p2,()->{c1.setAlive(false);return c1;});
        program(c2,()->{throw new AssertionError("Dead unit attacked");});
        s.simulate(army(p2,p1),army(c2,c1));
        check(moves.equals(List.of("p1:c2","c1:p1","p2:c1")), "battle sorted alternating, dead skipped");
        check(!c1.isAlive() && !c2.isAlive() && p2.isAlive(), "battle termination");

        moves.clear();
        p1.setAlive(true);c1.setAlive(true);
        program(p1,()->null);program(c1,()->null);
        s.simulate(army(p1),army(c1));
        check(moves.equals(List.of("p1:none","c1:none")), "battle no-target stalemate");

        moves.clear(); p1.setAlive(true);c1.setAlive(true);
        program(p1,()->{p1.setAlive(false);c1.setAlive(false);return c1;});
        s.simulate(army(p1),army(c1));
        check(moves.equals(List.of("p1:c1")), "battle simultaneous deaths");

        moves.clear(); p1.setAlive(true);c1.setAlive(true);c1.setHealth(3);
        program(p1,()->{c1.setHealth(c1.getHealth()-1);if(c1.getHealth()==0)c1.setAlive(false);return c1;});
        program(c1,()->null);
        s.simulate(army(p1),army(c1));
        check(moves.size()==5 && !c1.isAlive(),"battle multiple rounds");
        moves.clear();
        s.simulate(army(),army(p1));
        check(moves.isEmpty(),"battle empty army");

        moves.clear();
        Unit p=unit("p","x",3,1,1,0,0), c=unit("c","x",3,5,1,2,0),
                p3=unit("p3","x",3,1,1,0,1);
        program(c,()->null);program(p,()->null);program(p3,()->null);
        s.simulate(army(p,p3),army(c));
        check(moves.equals(List.of("c:none","p:none","p3:none")),"battle stronger starts, unequal armies");
        List<Unit> left=new ArrayList<>(), right=new ArrayList<>();
        for(int i=0;i<1000;i++){
            Unit u=unit("l"+i,"x",1,1,1,0,0), v=unit("r"+i,"x",1,1,1,2,0);
            program(u,()->null);program(v,()->null);left.add(u);right.add(v);
        }
        moves.clear();
        s.simulate(new Army(left),new Army(right));
        check(moves.size()==2000,"battle load 2000 units");
    }
}
