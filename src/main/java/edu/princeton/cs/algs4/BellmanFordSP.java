/******************************************************************************
 *  Compilation:  javac BellmanFordSP.java
 *  Execution:    java BellmanFordSP filename.txt s
 *  Dependencies: EdgeWeightedDigraph.java DirectedEdge.java Queue.java
 *                EdgeWeightedDirectedCycle.java
 *  Data files:   https://algs4.cs.princeton.edu/44sp/tinyEWDn.txt
 *                https://algs4.cs.princeton.edu/44sp/tinyEWDnc.txt
 *                https://algs4.cs.princeton.edu/44sp/mediumEWD.txt
 *                https://algs4.cs.princeton.edu/44sp/largeEWD.txt
 *
 *  Bellman-Ford shortest path algorithm. Computes the shortest path tree in
 *  edge-weighted digraph G from vertex s, or finds a negative cost cycle
 *  reachable from s.
 *
 *  % java BellmanFordSP tinyEWDn.txt 0
 *  0 to 0 ( 0.00)
 *  0 to 1 ( 0.93)  0->2  0.26   2->7  0.34   7->3  0.39   3->6  0.52   6->4 -1.25   4->5  0.35   5->1  0.32
 *  0 to 2 ( 0.26)  0->2  0.26
 *  0 to 3 ( 0.99)  0->2  0.26   2->7  0.34   7->3  0.39
 *  0 to 4 ( 0.26)  0->2  0.26   2->7  0.34   7->3  0.39   3->6  0.52   6->4 -1.25
 *  0 to 5 ( 0.61)  0->2  0.26   2->7  0.34   7->3  0.39   3->6  0.52   6->4 -1.25   4->5  0.35
 *  0 to 6 ( 1.51)  0->2  0.26   2->7  0.34   7->3  0.39   3->6  0.52
 *  0 to 7 ( 0.60)  0->2  0.26   2->7  0.34
 *
 *  % java BellmanFordSP tinyEWDnc.txt 0
 *  5->4 -0.66
 *  4->5  0.35
 *
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code BellmanFordSP} class represents a data type for solving the
 *  single-source shortest paths problem in edge-weighted digraphs.
 *  The edge weights must be finite and can be positive, negative, or zero.
 *  This class finds either a shortest path from the source vertex <em>s</em>
 *  to every reachable vertex or a negative cycle reachable from <em>s</em>.
 *  <p>
 *  This implementation uses a queue-based implementation of
 *  the Bellman-Ford-Moore algorithm.
 *  The constructor takes &Theta;(<em>E</em> <em>V</em>) time
 *  in the worst case, where <em>V</em> is the number of vertices and
 *  <em>E</em> is the number of edges. In practice, it performs much better.
 *  The {@code pathTo()} method takes time proportional to the number of
 *  vertices in the returned path, or constant time if no path exists.
 *  Each other instance method takes constant time.
 *  It uses &Theta;(<em>V</em>) extra space (not including the
 *  edge-weighted digraph).
 *  <p>
 *  If all edge weights are integers and every finite intermediate path sum
 *  has absolute value at most 2<sup>52</sup>, this implementation correctly
 *  computes shortest paths or detects a negative cycle reachable from the source.
 *  If no negative cycle is reachable from the source, every finite
 *  intermediate path sum has absolute value at most <em>V C</em> in
 *  exact arithmetic, where <em>V</em> is the number of vertices and
 *  <em>C</em> is the maximum absolute value of any edge weight.
 *  With noninteger weights, the absolute tolerance used in relaxation can
 *  suppress a genuine improvement even when the path sums are exactly representable.
 *  For example, on a one-vertex graph with a self-loop of weight
 *  &minus;2<sup>&minus;47</sup>, the algorithm misses the negative cycle.
 *  <p>
 *  For additional documentation,
 *  see <a href="https://algs4.cs.princeton.edu/44sp">Section 4.4</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class BellmanFordSP {
    // for floating-point precision issues
    private static final double EPSILON = 1E-14;

    private double[] distTo;               // distTo[v] = distance  of shortest s->v path
    private DirectedEdge[] edgeTo;         // edgeTo[v] = last edge on shortest s->v path
    private boolean[] onQueue;             // onQueue[v] = is v currently on the queue?
    private Queue<Integer> queue;          // queue of vertices to relax
    private Iterable<DirectedEdge> cycle;  // negative cycle (or null if no such cycle)

    /**
     * Computes a shortest path from {@code s} to every reachable vertex
     * or finds a negative cycle reachable from {@code s}.
     * @param digraph the edge-weighted digraph
     * @param s the source vertex
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     * @throws IllegalArgumentException if an edge weight is infinite
     */
    public BellmanFordSP(EdgeWeightedDigraph digraph, int s) {
        distTo  = new double[digraph.V()];
        edgeTo  = new DirectedEdge[digraph.V()];
        onQueue = new boolean[digraph.V()];
        for (int v = 0; v < digraph.V(); v++)
            distTo[v] = Double.POSITIVE_INFINITY;


        validateEdgeWeights(digraph);
        validateVertex(s);

        distTo[s] = 0.0;

        // Bellman-Ford algorithm
        queue = new Queue<Integer>();
        queue.enqueue(s);
        onQueue[s] = true;

        int edgesUntilCheck = digraph.V();
        while (!queue.isEmpty() && !hasNegativeCycle()) {
            int v = queue.dequeue();
            onQueue[v] = false;
            relax(digraph, v);

            // check for a negative cycle after examining at least V edges
            edgesUntilCheck -= digraph.outdegree(v);
            if (edgesUntilCheck <= 0) {
                findNegativeCycle();
                edgesUntilCheck = digraph.V();
            }
        }

        // check for a negative cycle one last time
        if (!hasNegativeCycle()) findNegativeCycle();

        assert check(digraph, s);
    }

    // relax vertex v and put other endpoints on queue if changed
    private void relax(EdgeWeightedDigraph digraph, int v) {
        for (DirectedEdge e : digraph.adj(v)) {
            int w = e.to();
            if (distTo[w] > distTo[v] + e.weight() + EPSILON) {
                distTo[w] = distTo[v] + e.weight();
                edgeTo[w] = e;
                if (!onQueue[w]) {
                    queue.enqueue(w);
                    onQueue[w] = true;
                }
            }
        }
    }

    /**
     * Is there a negative cycle reachable from the source vertex {@code s}?
     * @return {@code true} if there is a negative cycle reachable from the
     *    source vertex {@code s}, and {@code false} otherwise
     */
    public boolean hasNegativeCycle() {
        return cycle != null;
    }

    /**
     * Returns a negative cycle reachable from the source vertex {@code s}, or {@code null}
     * if there is no such cycle.
     * @return a negative cycle reachable from the source vertex {@code s}
     *    as an iterable of edges, and {@code null} if there is no such cycle
     */
    public Iterable<DirectedEdge> negativeCycle() {
        return cycle;
    }

    // find a cycle by following predecessor edges backward
    private void findNegativeCycle() {
        int V = edgeTo.length;
        int[] root = new int[V];
        for (int v = 0; v < V; v++)
            root[v] = -1;

        for (int s = 0; s < V; s++) {
            int v = s;
            while (edgeTo[v] != null && root[v] == -1) {
                root[v] = s;
                v = edgeTo[v].from();
            }

            // a vertex visited twice in this search is on a cycle
            if (root[v] == s) {
                Stack<DirectedEdge> edges = new Stack<DirectedEdge>();
                int w = v;
                do {
                    edges.push(edgeTo[w]);
                    w = edgeTo[w].from();
                } while (w != v);
                cycle = edges;
                return;
            }
        }
    }

    /**
     * Returns the length of a shortest path from the source vertex {@code s} to vertex {@code v}.
     * @param  v the destination vertex
     * @return the length of a shortest path from the source vertex {@code s} to vertex {@code v};
     *         {@code Double.POSITIVE_INFINITY} if no such path
     * @throws UnsupportedOperationException if there is a negative cost cycle reachable
     *         from the source vertex {@code s}
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public double distTo(int v) {
        validateVertex(v);
        if (hasNegativeCycle()) {
            throw new UnsupportedOperationException("Negative cost cycle exists");
        }
        return distTo[v];
    }

    /**
     * Is there a path from the source {@code s} to vertex {@code v}?
     * @param  v the destination vertex
     * @return {@code true} if there is a path from the source vertex
     *         {@code s} to vertex {@code v}, and {@code false} otherwise
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     * @throws UnsupportedOperationException if there is a negative cost cycle
     *         reachable from the source vertex {@code s}
     */
    public boolean hasPathTo(int v) {
        validateVertex(v);
        if (hasNegativeCycle()) {
            throw new UnsupportedOperationException("Negative cost cycle exists");
        }
        return distTo[v] < Double.POSITIVE_INFINITY;
    }

    /**
     * Returns a shortest path from the source {@code s} to vertex {@code v}.
     * @param  v the destination vertex
     * @return a shortest path from the source {@code s} to vertex {@code v}
     *         as an iterable of edges, and {@code null} if no such path
     * @throws UnsupportedOperationException if there is a negative cost cycle reachable
     *         from the source vertex {@code s}
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public Iterable<DirectedEdge> pathTo(int v) {
        validateVertex(v);
        if (hasNegativeCycle())
            throw new UnsupportedOperationException("Negative cost cycle exists");
        if (!hasPathTo(v)) return null;
        Stack<DirectedEdge> path = new Stack<DirectedEdge>();
        for (DirectedEdge e = edgeTo[v]; e != null; e = edgeTo[e.from()]) {
            path.push(e);
        }
        return path;
    }

    // check optimality conditions: either
    // (i) there exists a negative cycle reachable from s
    //     or
    // (ii)  for all edges e = v->w:            distTo[w] <= distTo[v] + e.weight()
    // (ii') for all edges e = v->w on the SPT: distTo[w] = distTo[v] + e.weight()
    // to account for floating-point roundoff error, we check weaker versions of (ii) and (ii')
    private boolean check(EdgeWeightedDigraph digraph, int s) {

        // check that the reported cycle is reachable from s and has negative weight
        if (hasNegativeCycle()) {

            // mark the vertices reachable from s
            boolean[] marked = new boolean[digraph.V()];
            Stack<Integer> stack = new Stack<Integer>();
            marked[s] = true;
            stack.push(s);
            while (!stack.isEmpty()) {
                int v = stack.pop();
                for (DirectedEdge e : digraph.adj(v)) {
                    int w = e.to();
                    if (!marked[w]) {
                        marked[w] = true;
                        stack.push(w);
                    }
                }
            }

            boolean[] seen = new boolean[digraph.V()];
            DirectedEdge first = null;
            DirectedEdge last = null;
            double weight = 0.0;
            for (DirectedEdge e : negativeCycle()) {
                if (e == null) {
                    System.err.println("null edge on negative cycle");
                    return false;
                }
                int v = e.from();
                if (v < 0 || v >= digraph.V()) {
                    System.err.println("invalid vertex " + v + " on negative cycle");
                    return false;
                }
                if (!marked[v]) {
                    System.err.println("vertex " + v + " on negative cycle is unreachable from " + s);
                    return false;
                }
                if (seen[v]) {
                    System.err.println("repeated vertex " + v + " on negative cycle");
                    return false;
                }
                seen[v] = true;

                // check that e belongs to the digraph
                boolean found = false;
                for (DirectedEdge f : digraph.adj(v)) {
                    if (e == f) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    System.err.println("edge " + e + " is not in the digraph");
                    return false;
                }

                // check that consecutive edges are incident
                if (first == null) first = e;
                else if (last.to() != v) {
                    System.err.println("edges " + last + " and " + e + " are not consecutive");
                    return false;
                }
                last = e;
                weight += e.weight();
            }

            if (first == null || last.to() != first.from()) {
                System.err.println("reported negative cycle is empty or does not close");
                return false;
            }
            if (!(weight < 0.0)) {
                System.err.println("error: weight of negative cycle = " + weight);
                return false;
            }
        }


        // no negative cycle reachable from source
        else {

            // check that distTo[v] and edgeTo[v] are consistent
            if (distTo[s] != 0.0 || edgeTo[s] != null) {
                System.err.println("distTo[s] and edgeTo[s] inconsistent");
                return false;
            }

            // follow the predecessor edges forward from s
            boolean[] marked = new boolean[digraph.V()];
            Stack<Integer> stack = new Stack<Integer>();
            marked[s] = true;
            stack.push(s);
            while (!stack.isEmpty()) {
                int v = stack.pop();
                for (DirectedEdge e : digraph.adj(v)) {
                    int w = e.to();
                    if (e == edgeTo[w] && !marked[w]) {
                        marked[w] = true;
                        stack.push(w);
                    }
                }
            }

            // check that the tree spans exactly the vertices with finite distance
            for (int v = 0; v < digraph.V(); v++) {
                if (marked[v]) {
                    if (!Double.isFinite(distTo[v])) return false;
                }
                else if (edgeTo[v] != null || distTo[v] != Double.POSITIVE_INFINITY) {
                    return false;
                }
            }

            // check that all edges e = v->w satisfy distTo[w] <= distTo[v] + e.weight() + EPSILON
            for (int v = 0; v < digraph.V(); v++) {
                for (DirectedEdge e : digraph.adj(v)) {
                    int w = e.to();
                    if (distTo[w] > distTo[v] + e.weight() + EPSILON) {
                        System.err.println("edge " + e + " not relaxed");
                        return false;
                    }
                }
            }

            // check that all edges e = v->w on SPT satisfy distTo[w] >= distTo[v] + e.weight()
            for (int w = 0; w < digraph.V(); w++) {
                if (edgeTo[w] == null) continue;
                DirectedEdge e = edgeTo[w];
                int v = e.from();
                if (w != e.to()) return false;
                if (distTo[v] + e.weight() > distTo[w]) {
                    System.err.println("edge " + e + " on shortest path not tight");
                    return false;
                }
            }
        }

        return true;
    }

    // throw an IllegalArgumentException unless {@code 0 <= v < V}
    private void validateVertex(int v) {
        int V = distTo.length;
        if (v < 0 || v >= V)
            throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V-1));
    }

    // throw an IllegalArgumentException if any edge weight is infinite
    private static void validateEdgeWeights(EdgeWeightedDigraph digraph) {
        for (int v = 0; v < digraph.V(); v++) {
            for (DirectedEdge e : digraph.adj(v)) {
                if (!Double.isFinite(e.weight())) {
                    throw new IllegalArgumentException("edge " + e + " must have finite weight");
                }
            }
        }
    }

    /**
     * Unit tests the {@code BellmanFordSP} data type.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        In in = new In(args[0]);
        int s = Integer.parseInt(args[1]);
        EdgeWeightedDigraph digraph = new EdgeWeightedDigraph(in);

        BellmanFordSP sp = new BellmanFordSP(digraph, s);

        // print negative cycle
        if (sp.hasNegativeCycle()) {
            for (DirectedEdge e : sp.negativeCycle())
                StdOut.println(e);
        }

        // print shortest paths
        else {
            for (int v = 0; v < digraph.V(); v++) {
                if (sp.hasPathTo(v)) {
                    StdOut.printf("%d to %d (%5.2f)  ", s, v, sp.distTo(v));
                    for (DirectedEdge e : sp.pathTo(v)) {
                        StdOut.print(e + "   ");
                    }
                    StdOut.println();
                }
                else {
                    StdOut.printf("%d to %d           no directed path\n", s, v);
                }
            }
        }

    }

}

/******************************************************************************
 *  Copyright 2002-2025, Robert Sedgewick and Kevin Wayne.
 *
 *  This file is part of algs4.jar, which accompanies the textbook
 *
 *      Algorithms, 4th edition by Robert Sedgewick and Kevin Wayne,
 *      Addison-Wesley Professional, 2011, ISBN 0-321-57351-X.
 *      http://algs4.cs.princeton.edu
 *
 *
 *  algs4.jar is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  algs4.jar is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with algs4.jar.  If not, see http://www.gnu.org/licenses.
 ******************************************************************************/
