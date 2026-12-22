package com.akashic.modern.advancements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Posição de cada nó de uma árvore desenhada da esquerda para a direita: a coluna é a profundidade, os filhos ficam em
 * volta da linha do pai e os ramos se encostam sem se cruzar.
 */
public final class TreeLayout<T> {

    public record Position(int column, int row) {}

    /** O desenho de um ramo, com as linhas contadas a partir da raiz dele. */
    private record Branch<T> (Map<T, Position> positions, List<int[]> edges) {}

    private final Map<T, List<T>> children = new HashMap<>();

    private TreeLayout() {}

    /** Posições de {@code nodes}, que têm uma raiz só e em que os pais vêm antes dos filhos. A raiz fica na linha zero. */
    public static <T> Map<T, Position> of(List<T> nodes, Function<T, T> parent) {
        TreeLayout<T> layout = new TreeLayout<>();
        T root = null;
        for (T node : nodes) {
            T above = parent.apply(node);
            if (above != null) layout.children.computeIfAbsent(above, k -> new ArrayList<>())
                .add(node);
            else if (root == null) root = node;
            else throw new IllegalArgumentException("Duas raízes: " + root + " e " + node);
        }
        return root == null ? Map.of() : layout.branch(root).positions;
    }

    private Branch<T> branch(T node) {
        List<Branch<T>> branches = new ArrayList<>();
        for (T child : children.getOrDefault(node, List.of())) branches.add(branch(child));

        // Cada ramo desce até não encostar em nenhum dos anteriores, em nenhuma coluna.
        List<Integer> offsets = new ArrayList<>();
        List<int[]> filled = new ArrayList<>();
        for (Branch<T> branch : branches) {
            int offset = offsets.isEmpty() ? 0 : Integer.MIN_VALUE;
            for (int depth = 0; depth < Math.min(filled.size(), branch.edges.size()); depth++)
                offset = Math.max(offset, filled.get(depth)[1] + 1 - branch.edges.get(depth)[0]);
            offsets.add(offset);
            for (int depth = 0; depth < branch.edges.size(); depth++) {
                int[] edge = branch.edges.get(depth);
                if (depth < filled.size()) filled.get(depth)[1] = edge[1] + offset;
                else filled.add(new int[] { edge[0] + offset, edge[1] + offset });
            }
        }

        int middle = offsets.isEmpty() ? 0 : Math.floorDiv(offsets.getFirst() + offsets.getLast(), 2);
        Map<T, Position> positions = new LinkedHashMap<>();
        positions.put(node, new Position(0, 0));
        for (int i = 0; i < branches.size(); i++) {
            int shift = offsets.get(i) - middle;
            branches.get(i).positions
                .forEach((n, at) -> positions.put(n, new Position(at.column + 1, at.row + shift)));
        }
        List<int[]> edges = new ArrayList<>();
        edges.add(new int[] { 0, 0 });
        for (int[] edge : filled) edges.add(new int[] { edge[0] - middle, edge[1] - middle });
        return new Branch<>(positions, edges);
    }
}
