package uk.ac.royalholloway.arcampustour
import android.view.View

object UIManager {
    /**
     * Animates a view to fade in and become visible.
     */
    fun fadeIn(view: View, duration: Long = 300) {
        view.visibility = View.VISIBLE
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(duration).start()
    }

    /**
     * Animates a view to fade out and then hide it.
     */
    fun fadeOut(view: View, duration: Long = 300, endAction: (() -> Unit)? = null) {
        view.animate().alpha(0f).setDuration(duration).withEndAction {
            view.visibility = View.GONE
            endAction?.invoke()
        }.start()
    }

    /**
     * Specialized animation for the info card sliding up.
     */
    fun slideUp(view: View) {
        view.alpha = 0f
        view.translationY = 100f
        view.visibility = View.VISIBLE
        view.animate().alpha(1f).translationY(0f).setDuration(400).start()
    }
}