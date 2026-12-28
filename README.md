<p align="center"><img src="docs/assets/banner.png" alt="cuill: A terminal text editor experiment in Clojure" width="880"></p>
<p align="center"><strong>A terminal text editor experiment in Clojure</strong></p>
<p align="center"><a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-cuill" alt="License"></a> <a href="https://github.com/conao3/clojure-cuill/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-cuill?style=flat" alt="GitHub stars"></a></p>
<p align="center"><a href="#quick-start">Quick Start</a> | <a href="#usage">Usage</a> | <a href="#development">Development</a> | <a href="#license">License</a></p>

Building terminal UIs in Clojure often starts with wiring up raw terminal mode, cursor movement, and viewport scrolling from scratch. `cuill` is a Lanterna-based terminal text editor experiment in Clojure that demonstrates a minimal scratch-buffer editor loop and an automated terminal demo.

![Editor](images/editor.png)

## Quick Start

Clone the repository and open the scratch editor:

```bash
git clone https://github.com/conao3/clojure-cuill.git
cd clojure-cuill

clj -M -m cuill.core --edit
```

On NixOS, pass the path to `stty` so Lanterna can configure the terminal:

```bash
clj -J-Dcom.googlecode.lanterna.terminal.UnixTerminal.sttyCommand=$(which stty) \
  -M -m cuill.core --edit
```

## Usage

`cuill` supports three modes:

```bash
# Run the default 6-second terminal demo
clj -M -m cuill.core

# Open an interactive temporary scratch buffer (no file I/O)
clj -M -m cuill.core --edit

# Print CLI usage (works in headless environments)
clj -M -m cuill.core --help
```

### Scratch Buffer Controls

- **Navigation**: Arrow keys, `Home`, and `End` with automatic viewport scrolling.
- **Editing**: Character input, `Enter`, `Backspace`, and `Delete`.
- **Exit**: `Ctrl-X` or `Esc`.

## Development

Run the test suite with:

```bash
clojure -M:test
```

## License

Apache-2.0. See [LICENSE](LICENSE) for details. Copyright (c) conao3.
