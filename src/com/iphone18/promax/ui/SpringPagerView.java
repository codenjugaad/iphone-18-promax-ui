package com.iphone18.promax.ui;

import android.content.Context;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.OverScroller;

/** Ultra-smooth 60/120Hz horizontal paged home screen container (zero external deps). */
public final class SpringPagerView extends ViewGroup {
    public interface PageListener {
        void onPageChanged(int page);
    }

    private final OverScroller scroller;
    private final int touchSlop;
    private VelocityTracker velocityTracker;
    private float lastX = 0f;
    private float downX = 0f;
    private float downY = 0f;
    private boolean dragging = false;
    private int currentPage = 0;
    private PageListener listener;

    public SpringPagerView(Context context) {
        super(context);
        scroller = new OverScroller(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setPageListener(PageListener listener) {
        this.listener = listener;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageCount() {
        return getChildCount();
    }

    public void snapToPage(int page) {
        if (getChildCount() == 0) return;
        int target = Math.max(0, Math.min(getChildCount() - 1, page));
        int dx = target * getWidth() - getScrollX();
        scroller.startScroll(getScrollX(), 0, dx, 0, 320);
        if (target != currentPage) {
            currentPage = target;
            if (listener != null) listener.onPageChanged(currentPage);
        }
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        setMeasuredDimension(w, h);
        int childW = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
        int childH = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(childW, childH);
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            child.layout(i * w, 0, (i + 1) * w, h);
        }
        if (currentPage >= getChildCount()) currentPage = Math.max(0, getChildCount() - 1);
        scrollTo(currentPage * w, 0);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (getChildCount() <= 1) return false;
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = ev.getX();
                downY = ev.getY();
                dragging = !scroller.isFinished();
                if (dragging) scroller.abortAnimation();
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(ev.getX() - downX);
                float dy = Math.abs(ev.getY() - downY);
                if (dx > touchSlop && dx > dy * 1.15f) {
                    dragging = true;
                    lastX = ev.getX();
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                break;
        }
        return dragging;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (getChildCount() == 0) return false;
        if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        velocityTracker.addMovement(ev);

        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!scroller.isFinished()) scroller.abortAnimation();
                lastX = ev.getX();
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = lastX - ev.getX();
                lastX = ev.getX();
                int maxScroll = Math.max(0, (getChildCount() - 1) * getWidth());
                int targetX = Math.round(getScrollX() + dx);
                // Elastic rubber-band at edges
                if (targetX < 0) targetX = (int) (targetX * 0.35f);
                if (targetX > maxScroll) targetX = maxScroll + (int) ((targetX - maxScroll) * 0.35f);
                scrollTo(targetX, 0);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                velocityTracker.computeCurrentVelocity(1000);
                float vx = velocityTracker.getXVelocity();
                int page = currentPage;
                int w = Math.max(1, getWidth());
                if (vx < -450) {
                    page = Math.min(getChildCount() - 1, currentPage + 1);
                } else if (vx > 450) {
                    page = Math.max(0, currentPage - 1);
                } else {
                    page = Math.round((float) getScrollX() / w);
                }
                snapToPage(page);
                dragging = false;
                if (velocityTracker != null) {
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
                return true;
        }
        return super.onTouchEvent(ev);
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            scrollTo(scroller.getCurrX(), scroller.getCurrY());
            postInvalidateOnAnimation();
        }
    }
}
