/******************************************************************************
 *  Compilation:  javac BinaryOut.java
 *  Execution:    java BinaryOut output < input
 *  Dependencies: none
 *
 *  Write binary data to an output stream, either one 1-bit boolean,
 *  one 8-bit byte or char, one 16-bit short, one 32-bit int or float,
 *  or one 64-bit long or double at a time. The output stream can be
 *  standard output, a file, an OutputStream or a Socket.
 *
 *  The bytes written are not aligned.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.Socket;

/**
 *  The {@code BinaryOut} data type provides a basic capability for
 *  converting primitive type variables ({@code boolean}, {@code byte},
 *  {@code char}, {@code short}, {@code int}, {@code long}, {@code float},
 *  and {@code double}) to sequences of bits and writing them to an
 *  output stream.
 *  The output stream can be standard output, a file, an OutputStream or a Socket.
 *  Uses big-endian (most-significant byte first).
 *  <p>
 *  Call {@link #flush()} or {@link #close()} when finished writing bits.
 *  After the stream is closed, attempts to write or flush throw an
 *  {@link UncheckedIOException}.
 *  <p>
 *  When writing through a {@link PrintStream}, such as {@code System.out},
 *  an interrupted write may lose data without throwing an exception.
 *  The {@code PrintStream} may handle an {@link java.io.InterruptedIOException}
 *  by setting the current thread's interrupt status without setting
 *  its error flag.
 *  <p>
 *  The client should not intermix calls to {@code BinaryOut} with calls
 *  to {@code Out}; otherwise unexpected behavior will result.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public final class BinaryOut {

    private final OutputStream destination;  // the underlying output stream
    private BufferedOutputStream out;        // the buffered output stream
    private int buffer;                      // 8-bit buffer of bits to write out
    private int n;                           // number of bits remaining in buffer
    private boolean isClosed = false;        // is the output stream closed?

   /**
     * Initializes a binary output stream from standard output.
     */
    public BinaryOut() {
        this(System.out);
    }

   /**
     * Initializes a binary output stream from an {@code OutputStream}.
     * @param os the {@code OutputStream}
     * @throws IllegalArgumentException if {@code os} is {@code null}
     */
    public BinaryOut(OutputStream os) {
        if (os == null) throw new IllegalArgumentException("output stream is null");
        destination = os;
        out = new BufferedOutputStream(destination);
    }

   /**
     * Initializes a binary output stream from a file.
     * @param  filename the name of the file
     * @throws IllegalArgumentException if {@code filename} is {@code null}
     * @throws IllegalArgumentException if {@code filename} is the empty string
     * @throws IllegalArgumentException if cannot write the file {@code filename}
     */
    public BinaryOut(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("filename argument is null");
        }

        if (filename.length() == 0) {
            throw new IllegalArgumentException("filename argument is the empty string");
        }

        try {
            destination = new FileOutputStream(filename);
            out = new BufferedOutputStream(destination);
        }
        catch (IOException e) {
            throw new IllegalArgumentException("could not create file '" + filename + "' for writing", e);
        }
    }

   /**
     * Initializes a binary output stream from a socket.
     * @param socket the socket
     * @throws IllegalArgumentException if {@code socket} is {@code null}
     * @throws IllegalArgumentException if cannot create output stream from socket
     */
    public BinaryOut(Socket socket) {
        if (socket == null) {
            throw new IllegalArgumentException("socket argument is null");
        }

        try {
            destination = socket.getOutputStream();
            out = new BufferedOutputStream(destination);
        }
        catch (IOException e) {
            throw new IllegalArgumentException("could not create output stream from socket", e);
        }
    }


   /**
     * Writes the specified bit to the binary output stream.
     * @param x the bit
     */
    private void writeBit(boolean x) {
        ensureOpen();

        // a previous write may have failed with a full buffer
        if (n == 8) clearBuffer();

        // add bit to buffer
        buffer <<= 1;
        if (x) buffer |= 1;

        // if buffer is full (8 bits), write out as a single byte
        n++;
        if (n == 8) clearBuffer();
    }

   /**
     * Writes the 8-bit byte to the binary output stream.
     * @param x the byte
     */
    private void writeByte(int x) {
        ensureOpen();

        assert x >= 0 && x < 256;

        // optimized if byte-aligned
        if (n == 0) {
            try {
                out.write(x);
            }
            catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return;
        }

        // otherwise write one bit at a time
        for (int i = 0; i < 8; i++) {
            boolean bit = ((x >>> (8 - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }

    // write out any remaining bits in buffer to the binary output stream, padding with 0s
    private void clearBuffer() {
        if (n == 0) return;
        int paddedByte = buffer << (8 - n);
        try {
            out.write(paddedByte);
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        n = 0;
        buffer = 0;
    }

   /**
     * Flushes the binary output stream, padding 0s if the number of bits
     * written so far is not a multiple of 8.
     * @throws UncheckedIOException if the stream is closed or an I/O error is detected
     */
    public void flush() {
        ensureOpen();
        clearBuffer();
        try {
            out.flush();
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        checkForError();
    }

   /**
     * Flushes and closes the binary output stream.
     * If the stream is already closed, this method does nothing.
     * @throws UncheckedIOException if an I/O error is detected
     */
    public void close() {
        if (isClosed) return;

        // close the underlying stream directly so a failed flush is not retried
        try (OutputStream stream = destination) {
            flush();
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        finally {
            isClosed = true;
        }
        checkForError();
    }

    // A PrintStream records I/O errors in a flag.
    private void checkForError() {
        if (destination instanceof PrintStream && ((PrintStream) destination).checkError()) {
            throw new UncheckedIOException(new IOException("error writing to binary output stream"));
        }
    }

    // ensure that the binary output stream is open before writing to it;
    // if not, throw an exception
    private void ensureOpen() {
        if (isClosed) {
            throw new UncheckedIOException(new IOException("binary output stream is closed"));
        }
    }

   /**
     * Writes the specified bit to the binary output stream.
     * @param x the {@code boolean} to write
     */
    public void write(boolean x) {
        writeBit(x);
    }

   /**
     * Writes the 8-bit byte to the binary output stream.
     * @param x the {@code byte} to write.
     */
    public void write(byte x) {
        writeByte(x & 0xff);
    }

   /**
     * Writes the 32-bit int to the binary output stream.
     * @param x the {@code int} to write
     */
    public void write(int x) {
        writeByte((x >>> 24) & 0xff);
        writeByte((x >>> 16) & 0xff);
        writeByte((x >>>  8) & 0xff);
        writeByte((x >>>  0) & 0xff);
    }

   /**
     * Writes {@code x} to the binary output stream using {@code r} bits.
     * If {@code r == 32}, this is equivalent to calling {@code write(x)}
     * and any {@code int} value is permitted.
     *
     * @param  x the integer to write
     * @param  r the number of bits to write
     * @throws IllegalArgumentException unless {@code 1 <= r <= 32}
     * @throws IllegalArgumentException if {@code r < 32} and {@code x}
     *         is outside the range 0 to 2<sup><em>r</em></sup> &minus; 1, inclusive
     */
    public void write(int x, int r) {
        if (r == 32) {
            write(x);
            return;
        }
        if (r < 1 || r > 32)         throw new IllegalArgumentException("Illegal value for r = " + r);
        if (x < 0 || x >= (1L << r)) throw new IllegalArgumentException("Illegal " + r + "-bit int = " + x);
        for (int i = 0; i < r; i++) {
            boolean bit = ((x >>> (r - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }


   /**
     * Writes the 64-bit double to the binary output stream.
     * @param x the {@code double} to write
     */
    public void write(double x) {
        write(Double.doubleToRawLongBits(x));
    }

   /**
     * Writes the 64-bit long to the binary output stream.
     * @param x the {@code long} to write
     */
    public void write(long x) {
        writeByte((int) ((x >>> 56) & 0xff));
        writeByte((int) ((x >>> 48) & 0xff));
        writeByte((int) ((x >>> 40) & 0xff));
        writeByte((int) ((x >>> 32) & 0xff));
        writeByte((int) ((x >>> 24) & 0xff));
        writeByte((int) ((x >>> 16) & 0xff));
        writeByte((int) ((x >>>  8) & 0xff));
        writeByte((int) ((x >>>  0) & 0xff));
    }

   /**
     * Writes the 32-bit float to the binary output stream.
     * @param x the {@code float} to write
     */
    public void write(float x) {
        write(Float.floatToRawIntBits(x));
    }

   /**
     * Writes the 16-bit short to the binary output stream.
     * @param x the {@code short} to write
     */
    public void write(short x) {
        writeByte((x >>>  8) & 0xff);
        writeByte((x >>>  0) & 0xff);
    }

   /**
     * Writes the 8-bit char to the binary output stream.
     *
     * @param  x the {@code char} to write
     * @throws IllegalArgumentException unless {@code x} is between 0 and 255
     */
    public void write(char x) {
        if (x >= 256) throw new IllegalArgumentException("Illegal 8-bit char = " + x);
        writeByte(x);
    }

   /**
     * Writes the <em>r</em>-bit char to the binary output stream.
     *
     * @param  x the {@code char} to write
     * @param  r the number of relevant bits in the char
     * @throws IllegalArgumentException unless {@code r} is between 1 and 16
     * @throws IllegalArgumentException unless {@code x} is between 0 and 2<sup>r</sup> - 1
     */
    public void write(char x, int r) {
        if (r == 8) {
            write(x);
            return;
        }
        if (r < 1 || r > 16) throw new IllegalArgumentException("Illegal value for r = " + r);
        if (x >= (1 << r))   throw new IllegalArgumentException("Illegal " + r + "-bit char = " + x);
        for (int i = 0; i < r; i++) {
            boolean bit = ((x >>> (r - i - 1)) & 1) == 1;
            writeBit(bit);
        }
    }

   /**
     * Writes the string of 8-bit characters to the binary output stream.
     * If any character is invalid, no bits are written.
     *
     * @param  s the {@code String} to write
     * @throws IllegalArgumentException if any character in the string is not
     *         between 0 and 255
     */
    public void write(String s) {
        write(s, 8);
    }

   /**
     * Writes the string of <em>r</em>-bit characters to the binary output stream.
     * If any character is invalid, no bits are written.
     *
     * @param  s the {@code String} to write
     * @param  r the number of relevant bits in each character
     * @throws IllegalArgumentException unless {@code r} is between 1 and 16
     * @throws IllegalArgumentException if any character in the string is not
     *         between 0 and 2<sup>r</sup> - 1
     */
    public void write(String s, int r) {
        ensureOpen();

        if (r < 1 || r > 16) {
            throw new IllegalArgumentException("Illegal value for r = " + r);
        }

        // validate all characters before writing any bits
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) >= (1 << r)) {
                throw new IllegalArgumentException("Illegal " + r + "-bit char = " + s.charAt(i));
            }
        }

        for (int i = 0; i < s.length(); i++)
            write(s.charAt(i), r);
    }

    /**
     * Reads binary data from standard input and writes it to the file
     * specified as the command-line argument.
     * If the file already exists, its contents are discarded.
     *
     * @param args the command-line arguments
     * @throws IllegalArgumentException unless exactly one filename is specified
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: java BinaryOut output < input");
        }

        // create binary output stream to write to file
        String filename = args[0];
        BinaryOut out = new BinaryOut(filename);
        BinaryIn  in  = new BinaryIn();

        // read from standard input and write to file
        while (!in.isEmpty()) {
            char c = in.readChar();
            out.write(c);
        }
        out.flush();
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
