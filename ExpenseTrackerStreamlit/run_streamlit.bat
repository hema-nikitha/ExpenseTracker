@echo off
REM Starts the Streamlit website in its own virtual environment .venv
REM The first run creates .venv and installs the libraries; later runs start straight away.
cd /d "%~dp0"

REM Use Python 3.11: Streamlit needs Python 3.9 or newer, and plain "python" may be an older one.
set "PY=%LOCALAPPDATA%\Programs\Python\Python311\python.exe"
if not exist "%PY%" set "PY=py -3.11"

REM Remove a .venv made with an old Python, or one whose install did not finish
if exist ".venv\Scripts\python.exe" (
    ".venv\Scripts\python.exe" -c "import sys; sys.exit(0 if sys.version_info >= (3, 10) else 1)"
    if errorlevel 1 rmdir /s /q .venv
)
if exist ".venv" if not exist ".venv\installed.ok" rmdir /s /q .venv

if not exist ".venv\Scripts\python.exe" (
    echo Creating the virtual environment .venv with Python 3.11 ...
    %PY% -m venv .venv
    if errorlevel 1 goto :error
    echo Installing libraries - first time only, this takes a few minutes ...
    ".venv\Scripts\python.exe" -m pip install --upgrade pip
    ".venv\Scripts\python.exe" -m pip install -r requirements.txt -r ..\ExpenseTrackerAI\requirements.txt
    if errorlevel 1 goto :error
    echo ok> ".venv\installed.ok"
)

echo Starting Streamlit at http://localhost:8501 ...
".venv\Scripts\python.exe" -m streamlit run app.py
pause
exit /b

:error
echo.
echo Something went wrong. Copy the message above and send it to Claude.
pause
