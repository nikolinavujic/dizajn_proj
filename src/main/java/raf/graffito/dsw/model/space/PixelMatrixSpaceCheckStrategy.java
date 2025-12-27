package raf.graffito.dsw.model.space;

import raf.graffito.dsw.model.structures.Slide;
import raf.graffito.dsw.prototype.ElementItem;

public class PixelMatrixSpaceCheckStrategy implements SpaceCheckStrategy {

    @Override
    public boolean hasEnoughSpace(Slide slide, ElementItem newElement) {
        int slideWidth = slide.getWidth();
        int slideHeight = slide.getHeight();
        int totalPixels = slideWidth * slideHeight;

        boolean[][] matrix = new boolean[slideWidth][slideHeight];

        // 1️⃣ Obeleži zauzete piksele postojećih elemenata
        for (ElementItem el : slide.getElements()) {
            markOccupied(matrix, el);
        }

        // 2️⃣ Obeleži piksele koje bi zauzeo novi element
        markOccupied(matrix, newElement);

        // 3️⃣ Prebroj zauzete piksele
        int occupiedPixels = countOccupied(matrix);
        int freePixels = totalPixels - occupiedPixels;

        double freeRatio = (double) freePixels / totalPixels;

        // mora ostati >= 20% slobodnog prostora
        return freeRatio >= 0.20;
    }

    private void markOccupied(boolean[][] matrix, ElementItem el) {
        for (int x = el.getX(); x < el.getX() + el.getWidth(); x++) {
            for (int y = el.getY(); y < el.getY() + el.getHeight(); y++) {
                if (x >= 0 && y >= 0 && x < matrix.length && y < matrix[0].length) {
                    matrix[x][y] = true;
                }
            }
        }
    }

    private int countOccupied(boolean[][] matrix) {
        int count = 0;
        for (boolean[] row : matrix)
            for (boolean cell : row)
                if (cell) count++;
        return count;
    }
}
