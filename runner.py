import contextlib
import io
import traceback


def run_code(source):
    """Run a Python source string and return stdout/stderr or a traceback."""
    output = io.StringIO()
    scope = {
        "__name__": "__main__",
        "__file__": "<codelab-editor>",
    }
    try:
        with contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
            exec(compile(source, "<codelab-editor>", "exec"), scope, scope)
        result = output.getvalue()
        return result if result else "تم التنفيذ بنجاح (لا توجد مخرجات)."
    except BaseException:
        return output.getvalue() + traceback.format_exc()
