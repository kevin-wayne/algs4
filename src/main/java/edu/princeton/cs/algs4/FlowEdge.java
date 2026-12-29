/******************************************************************************
 *  Compilation:  javac FlowEdge.java
 *  Execution:    java FlowEdge
 *  Dependencies: StdOut.java
 *
 *  Capacitated edge with a flow in a flow network.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code FlowEdge} class represents a capacitated edge with a
 *  flow in a {@link FlowNetwork}. Each edge consists of two integers
 *  (naming the two vertices), a nonnegative capacity, and a nonnegative
 *  flow. The capacity may be positive infinity, but the flow must be finite.
 *  The data type provides methods for accessing the two endpoints,
 *  the capacity, and the flow. It also provides methods for changing the
 *  flow and determining the residual capacity of the edge.
 *  <p>
 *  For additional documentation, see <a href="https://algs4.cs.princeton.edu/64maxflow">Section 6.4</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class FlowEdge {
    // to deal with floating-point roundoff errors
    private static final double FLOATING_POINT_EPSILON = 1.0E-10;

    private final int v;             // from
    private final int w;             // to
    private final double capacity;   // capacity
    private double flow;             // flow

    /**
     * Initializes an edge from vertex {@code v} to vertex {@code w} with
     * the given {@code capacity} and zero flow.
     * @param v the tail vertex
     * @param w the head vertex
     * @param capacity the capacity of the edge
     * @throws IllegalArgumentException if either {@code v} or {@code w}
     *    is a negative integer
     * @throws IllegalArgumentException if {@code capacity} is negative or {@code NaN}
     */
    public FlowEdge(int v, int w, double capacity) {
        if (v < 0) throw new IllegalArgumentException("vertex index must be a non-negative integer");
        if (w < 0) throw new IllegalArgumentException("vertex index must be a non-negative integer");
        if (!(capacity >= 0.0)) throw new IllegalArgumentException("Edge capacity must be non-negative");
        this.v         = v;
        this.w         = w;
        this.capacity  = capacity;
        this.flow      = 0.0;
    }

    /**
     * Initializes an edge from vertex {@code v} to vertex {@code w} with
     * the given {@code capacity} and {@code flow}.
     * @param v the tail vertex
     * @param w the head vertex
     * @param capacity the capacity of the edge
     * @param flow the flow on the edge
     * @throws IllegalArgumentException if either {@code v} or {@code w}
     *    is a negative integer
     * @throws IllegalArgumentException if {@code capacity} is negative or {@code NaN}
     * @throws IllegalArgumentException unless {@code flow} is finite
     *         and {@code 0.0 <= flow <= capacity}
     */
    public FlowEdge(int v, int w, double capacity, double flow) {
        if (v < 0) throw new IllegalArgumentException("vertex index must be a non-negative integer");
        if (w < 0) throw new IllegalArgumentException("vertex index must be a non-negative integer");
        if (!(capacity >= 0.0))     throw new IllegalArgumentException("edge capacity must be non-negative");
        if (!Double.isFinite(flow)) throw new IllegalArgumentException("Flow must be finite");
        if (!(flow <= capacity))    throw new IllegalArgumentException("flow exceeds capacity");
        if (!(flow >= 0.0))         throw new IllegalArgumentException("flow must be non-negative");
        this.v         = v;
        this.w         = w;
        this.capacity  = capacity;
        this.flow      = flow;
    }

    /**
     * Initializes a flow edge from another flow edge.
     * @param e the edge to copy
     */
    public FlowEdge(FlowEdge e) {
        this.v         = e.v;
        this.w         = e.w;
        this.capacity  = e.capacity;
        this.flow      = e.flow;
    }

    /**
     * Returns the tail vertex of the edge.
     * @return the tail vertex of the edge
     */
    public int from() {
        return v;
    }

    /**
     * Returns the head vertex of the edge.
     * @return the head vertex of the edge
     */
    public int to() {
        return w;
    }

    /**
     * Returns the capacity of the edge.
     * @return the capacity of the edge
     */
    public double capacity() {
        return capacity;
    }

    /**
     * Returns the flow on the edge.
     * @return the flow on the edge
     */
    public double flow() {
        return flow;
    }

    /**
     * Returns the endpoint of the edge that is different from the given vertex
     * (unless the edge represents a self-loop in which case it returns the same vertex).
     * @param vertex one endpoint of the edge
     * @return the endpoint of the edge that is different from the given vertex
     *   (unless the edge represents a self-loop in which case it returns the same vertex)
     * @throws IllegalArgumentException if {@code vertex} is not one of the endpoints
     *   of the edge
     */
    public int other(int vertex) {
        if      (vertex == v) return w;
        else if (vertex == w) return v;
        else throw new IllegalArgumentException("invalid endpoint");
    }

    /**
     * Returns the residual capacity of the edge in the direction
     *  to the given {@code vertex}.
     * @param vertex one endpoint of the edge
     * @return the residual capacity toward {@code vertex}, which is
     *         {@code flow()} for the tail and {@code capacity() - flow()}
     *         for the head. A self-loop uses the tail case.
     * @throws IllegalArgumentException if {@code vertex} is not one of the endpoints of the edge
     */
    public double residualCapacityTo(int vertex) {
        if      (vertex == v) return flow;              // backward edge
        else if (vertex == w) return capacity - flow;   // forward edge
        else throw new IllegalArgumentException("invalid endpoint");
    }

    /**
     * Sends {@code delta} units of residual flow toward {@code vertex}.
     * Sending flow toward the head increases the flow on the edge.
     * Sending flow toward the tail decreases it.
     * A self-loop uses the tail case.
     * <p>
     * If the computed flow falls outside the interval from {@code 0.0}
     * to {@code capacity()} by at most {@value #FLOATING_POINT_EPSILON},
     * it is rounded to the nearer endpoint.
     * @param vertex one endpoint of the edge
     * @param delta the amount of residual flow to send
     * @throws IllegalArgumentException if {@code vertex} is not one of the endpoints
     *         of the edge
     * @throws IllegalArgumentException unless {@code delta} is finite
     *         and nonnegative
     * @throws IllegalArgumentException if the resulting flow is nonfinite
     *         or outside the interval from {@code 0.0} to {@code capacity()}
     *         after the rounding adjustment
     */
    public void addResidualFlowTo(int vertex, double delta) {
        if (!(delta >= 0.0))
            throw new IllegalArgumentException("Delta must be non-negative");

        double nextFlow;
        if      (vertex == v) nextFlow = flow - delta;  // backward edge
        else if (vertex == w) nextFlow = flow + delta;  // forward edge
        else throw new IllegalArgumentException("invalid endpoint");

        // Round to 0 or capacity if within floating-point tolerance.
        if (nextFlow < 0.0 && nextFlow >= -FLOATING_POINT_EPSILON)
            nextFlow = 0.0;
        if (nextFlow > capacity && nextFlow - capacity <= FLOATING_POINT_EPSILON)
            nextFlow = capacity;

        if (!Double.isFinite(nextFlow))
            throw new IllegalArgumentException("Flow must be finite");
        if (!(nextFlow >= 0.0))
            throw new IllegalArgumentException("Flow is negative");
        if (!(nextFlow <= capacity))
            throw new IllegalArgumentException("Flow exceeds capacity");

        flow = nextFlow;
    }


    /**
     * Returns a string representation of the edge.
     * @return a string representation of the edge
     */
    public String toString() {
        return v + "->" + w + " " + flow + "/" + capacity;
    }


   /**
     * Unit tests the {@code FlowEdge} data type.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        FlowEdge e = new FlowEdge(12, 23, 4.56);
        StdOut.println(e);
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
