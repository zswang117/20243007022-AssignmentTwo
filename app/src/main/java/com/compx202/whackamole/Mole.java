package com.compx202.whackamole;

import android.widget.ImageView;

/**
 * One of the nine holes of the 3x3 grid. The mole object remembers which hole
 * it belongs to, the view that displays it and whether a mole is currently
 * showing in it (Appendix D: Mole).
 */
public class Mole {

    private int index;
    private ImageView imageView;
    private boolean isVisible;

    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }
}
