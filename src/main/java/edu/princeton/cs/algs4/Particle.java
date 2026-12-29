/******************************************************************************
 *  Compilation:  javac Particle.java
 *  Execution:    none
 *  Dependencies: StdDraw.java
 *
 *  A particle moving in the unit box with a given position, velocity,
 *  radius, and mass.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

import java.awt.Color;

/**
 *  The {@code Particle} class represents a particle moving in the unit box,
 *  with a given position, velocity, radius, and mass. Methods are provided
 *  for moving the particle and for predicting and resolving elastic
 *  collisions with vertical walls, horizontal walls, and other particles.
 *  This data type is mutable because the position and velocity change.
 *  <p>
 *  For additional documentation,
 *  see <a href="https://algs4.cs.princeton.edu/61event">Section 6.1</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class Particle {
    private static final double INFINITY = Double.POSITIVE_INFINITY;
    private static final int MAX_TRIALS = 10000;  // attempts per random particle

    private double rx, ry;        // position
    private double vx, vy;        // velocity
    private int count;            // number of collisions so far
    private final double radius;  // radius
    private final double mass;    // mass
    private final Color color;    // color


    /**
     * Initializes a particle with the specified position, velocity, radius, mass, and color.
     *
     * @param  rx <em>x</em>-coordinate of position
     * @param  ry <em>y</em>-coordinate of position
     * @param  vx <em>x</em>-coordinate of velocity
     * @param  vy <em>y</em>-coordinate of velocity
     * @param  radius the radius
     * @param  mass the mass
     * @param  color the color
     * @throws IllegalArgumentException unless {@code 0 < radius < 0.5}
     * @throws IllegalArgumentException unless {@code mass} is positive and finite
     * @throws IllegalArgumentException if {@code vx} or {@code vy} is NaN or infinite
     * @throws IllegalArgumentException if {@code color} is null
     * @throws IllegalArgumentException if the particle is not entirely
     *         within the unit box
     */
    public Particle(double rx, double ry, double vx, double vy, double radius, double mass, Color color) {
        if (!(radius > 0.0 && radius < 0.5))
            throw new IllegalArgumentException("radius must be positive and less than 0.5");
        if (!Double.isFinite(mass) || mass <= 0.0)
            throw new IllegalArgumentException("mass must be positive and finite");
        if (!Double.isFinite(vx) || !Double.isFinite(vy))
            throw new IllegalArgumentException("velocity components must be finite");
        if (color == null)
            throw new IllegalArgumentException("color is null");
        if (!(radius <= rx && rx <= 1.0 - radius))
            throw new IllegalArgumentException("out-of-bounds rx");
        if (!(radius <= ry && ry <= 1.0 - radius))
            throw new IllegalArgumentException("out-of-bounds ry");
        this.vx = vx;
        this.vy = vy;
        this.rx = rx;
        this.ry = ry;
        this.radius = radius;
        this.mass   = mass;
        this.color  = color;
    }

    /**
     * Initializes a particle with a random position and velocity.
     * The position is chosen uniformly at random among positions
     * for which the particle lies entirely within the unit box.
     * The velocity in either direction is chosen uniformly at random.
     */
    public Particle() {
        radius = 0.02;
        rx     = StdRandom.uniformDouble(radius, 1.0 - radius);
        ry     = StdRandom.uniformDouble(radius, 1.0 - radius);
        vx     = StdRandom.uniformDouble(-0.005, 0.005);
        vy     = StdRandom.uniformDouble(-0.005, 0.005);
        mass   = 0.5;
        color  = Color.BLACK;
    }

    /**
     * Moves this particle in a straight line (based on its velocity)
     * for the specified amount of time.
     *
     * @param  dt the amount of time
     */
    public void move(double dt) {
        rx += vx * dt;
        ry += vy * dt;
    }

    /**
     * Draws this particle to standard draw.
     */
    public void draw() {
        StdDraw.setPenColor(color);
        StdDraw.filledCircle(rx, ry, radius);
    }

    /**
     * Returns the number of collisions involving this particle with
     * vertical walls, horizontal walls, or other particles.
     * This is equal to the number of calls to {@link #bounceOff},
     * {@link #bounceOffVerticalWall}, and
     * {@link #bounceOffHorizontalWall}.
     *
     * @return the number of collisions involving this particle with
     *         vertical walls, horizontal walls, or other particles
     */
    public int count() {
        return count;
    }

    /**
     * Returns the amount of time for this particle to collide with the specified
     * particle, assuming no intervening collisions.
     *
     * @param  that the other particle
     * @return the amount of time for this particle to collide with the specified
     *         particle, assuming no intervening collisions;
     *         {@code Double.POSITIVE_INFINITY} if the particles will not collide
     */
    public double timeToHit(Particle that) {
        if (this == that) return INFINITY;
        double dx  = that.rx - this.rx;
        double dy  = that.ry - this.ry;
        double dvx = that.vx - this.vx;
        double dvy = that.vy - this.vy;
        double dvdr = dx*dvx + dy*dvy;
        if (dvdr > 0) return INFINITY;
        double dvdv = dvx*dvx + dvy*dvy;
        if (dvdv == 0) return INFINITY;
        double drdr = dx*dx + dy*dy;
        double sigma = this.radius + that.radius;

        // if (drdr < sigma*sigma) StdOut.println("overlapping particles");

        // particles are touching and approaching each other
        if (drdr == sigma*sigma && dvdr < 0.0) return 0.0;


        double d = (dvdr*dvdr) - dvdv * (drdr - sigma*sigma);
        if (d < 0) return INFINITY;
        double t = -(dvdr + Math.sqrt(d)) / dvdv;

        // shouldn't happen, but seems to be needed for some extreme inputs
        // (floating-point precision when dvdv is close to 0, I think)
        if (t <= 0) return INFINITY;

        return t;
    }

    /**
     * Returns the amount of time for this particle to collide with a vertical
     * wall, assuming no intervening collisions.
     *
     * @return the amount of time for this particle to collide with a vertical wall,
     *         assuming no intervening collisions;
     *         {@code Double.POSITIVE_INFINITY} if the particle will not collide
     *         with a vertical wall
     */
    public double timeToHitVerticalWall() {
        if      (vx > 0) return (1.0 - radius - rx) / vx;
        else if (vx < 0) return (radius - rx) / vx;
        else             return INFINITY;
    }

    /**
     * Returns the amount of time for this particle to collide with a horizontal
     * wall, assuming no intervening collisions.
     *
     * @return the amount of time for this particle to collide with a horizontal wall,
     *         assuming no intervening collisions;
     *         {@code Double.POSITIVE_INFINITY} if the particle will not collide
     *         with a horizontal wall
     */
    public double timeToHitHorizontalWall() {
        if      (vy > 0) return (1.0 - radius - ry) / vy;
        else if (vy < 0) return (radius - ry) / vy;
        else             return INFINITY;
    }

    /**
     * Updates the velocities of this particle and the specified particle according
     * to the laws of elastic collision. Assumes that the particles are colliding
     * at this instant.
     *
     * @param  that the other particle
     */
    public void bounceOff(Particle that) {
        double dx  = that.rx - this.rx;
        double dy  = that.ry - this.ry;
        double dvx = that.vx - this.vx;
        double dvy = that.vy - this.vy;
        double dvdr = dx*dvx + dy*dvy;             // dv dot dr
        double dist = this.radius + that.radius;   // distance between particle centers at collision

        // magnitude of normal force
        double magnitude = 2 * this.mass * that.mass * dvdr / ((this.mass + that.mass) * dist);

        // normal force, and in x and y directions
        double fx = magnitude * dx / dist;
        double fy = magnitude * dy / dist;

        // update velocities according to normal force
        this.vx += fx / this.mass;
        this.vy += fy / this.mass;
        that.vx -= fx / that.mass;
        that.vy -= fy / that.mass;

        // update collision counts
        this.count++;
        that.count++;
    }

    /**
     * Updates the velocity of this particle upon collision with a vertical
     * wall (by reflecting the velocity in the <em>x</em>-direction).
     * Assumes that the particle is colliding with a vertical wall at this instant.
     */
    public void bounceOffVerticalWall() {
        vx = -vx;
        count++;
    }

    /**
     * Updates the velocity of this particle upon collision with a horizontal
     * wall (by reflecting the velocity in the <em>y</em>-direction).
     * Assumes that the particle is colliding with a horizontal wall at this instant.
     */
    public void bounceOffHorizontalWall() {
        vy = -vy;
        count++;
    }

    /**
     * Returns the kinetic energy of this particle.
     * The kinetic energy is given by the formula 1/2 <em>m</em> <em>v</em><sup>2</sup>,
     * where <em>m</em> is the mass of this particle and <em>v</em> is its velocity.
     *
     * @return the kinetic energy of this particle
     */
    public double kineticEnergy() {
        return 0.5 * mass * (vx*vx + vy*vy);
    }


    /**
     * Returns true if the interior of this particle intersects the
     * interior of the specified particle.
     * Two particles intersect if the distance between their centers
     * is strictly less than the sum of their radii.
     *
     * @param  that the other particle
     * @return {@code true} if the two particles intersect;
     *         {@code false} otherwise
     * @throws IllegalArgumentException if {@code that} is {@code null}
     */
    public boolean intersects(Particle that) {
        if (that == null) throw new IllegalArgumentException("particle is null");
        double dx = that.rx - this.rx;
        double dy = that.ry - this.ry;
        double sigma = this.radius + that.radius;
        return dx*dx + dy*dy < sigma*sigma;
    }

    /**
     * Returns an array of {@code n} random nonoverlapping particles.
     * The particles are generated one at a time. Each particle is
     * generated using the no-argument constructor until it does not
     * intersect any previously generated particle.
     *
     * @param  n the number of particles
     * @return an array of {@code n} random nonoverlapping particles
     * @throws IllegalArgumentException if {@code n} is negative
     * @throws IllegalStateException if a particle cannot be placed
     *         without overlap after {@value #MAX_TRIALS} trials
     */
    public static Particle[] randomParticles(int n) {
        if (n < 0) throw new IllegalArgumentException("number of particles is negative");

        Particle[] particles = new Particle[n];
        for (int i = 0; i < n; i++) {
            for (int trial = 0; trial < MAX_TRIALS; trial++) {
                Particle p = new Particle();

                // check whether p intersects any previous particle
                boolean intersects = false;
                for (int j = 0; j < i; j++) {
                    if (p.intersects(particles[j])) {
                        intersects = true;
                        break;
                    }
                }

                if (!intersects) {
                    particles[i] = p;
                    break;
                }
            }

            if (particles[i] == null) {
                throw new IllegalStateException("could not place particle " + i
                                                + " after " + MAX_TRIALS + " trials");
            }
        }
        return particles;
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
