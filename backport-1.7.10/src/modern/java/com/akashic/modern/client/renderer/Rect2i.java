package com.akashic.modern.client.renderer;

public class Rect2i {

    private int xPos, yPos, width, height;

    public Rect2i(int x, int y, int width, int height) {
        xPos = x;
        yPos = y;
        this.width = width;
        this.height = height;
    }

    public Rect2i intersect(Rect2i o) {
        int x = Math.max(xPos, o.xPos), y = Math.max(yPos, o.yPos);
        return new Rect2i(
            x,
            y,
            Math.max(Math.min(xPos + width, o.xPos + o.width) - x, 0),
            Math.max(Math.min(yPos + height, o.yPos + o.height) - y, 0));
    }

    public int getX() {
        return xPos;
    }

    public int getY() {
        return yPos;
    }

    public void setX(int x) {
        xPos = x;
    }

    public void setY(int y) {
        yPos = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setPosition(int x, int y) {
        xPos = x;
        yPos = y;
    }

    public boolean contains(int x, int y) {
        return x >= xPos && x <= xPos + width && y >= yPos && y <= yPos + height;
    }
}
