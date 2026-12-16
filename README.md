<h1 align="center">cuill</h1>

<p align="center"><strong>A terminal text editor experiment in Clojure</strong></p>

<p align="center"><a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-cuill" alt="License"></a> <a href="https://github.com/conao3/clojure-cuill/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-cuill?style=flat" alt="GitHub stars"></a></p>

<p align="center"><a href="#installation">Installation</a> | <a href="#usage">Usage</a> | <a href="#license">License</a></p>

## Overview

cuill is an Emacs-inspired text editor experiment built on [Lanterna](https://github.com/mabe02/lanterna). It includes the original terminal demo and an optional scratch buffer for trying basic editing.

## Requirements

- Java 8 or later
- Clojure CLI tools

## Installation

Clone the repository:

```bash
git clone https://github.com/conao3/clojure-cuill.git
cd clojure-cuill
```

## Usage

Run the original demo. It draws two strings and exits after about six seconds:

```bash
clj -M -m cuill.core
```

On NixOS, which has no `/bin/stty`, pass the path to `stty`:

```bash
clj -J-Dcom.googlecode.lanterna.terminal.UnixTerminal.sttyCommand=/run/current-system/sw/bin/stty -M -m cuill.core
```

<img src="images/editor.png" width="836" alt="cuill drawing Hello, then Yello in yellow on blue, in a terminal">

The screenshot shows the demo in the foot terminal.

### Scratch editor

Open an empty, temporary buffer. On NixOS, use the same JVM option as above
and append `--edit` to the command.

```bash
clj -M -m cuill.core --edit
```

- Type to insert text, and use Enter to split a line.
- Use the arrow keys to move and Home or End to jump within a line. The view
  scrolls to follow the cursor and redraws when the terminal resizes.
- Backspace and Delete remove characters or join neighboring lines at a line boundary.
- Press Ctrl-X or Esc to quit. The buffer is discarded; the editor does not open or save files.

The scratch buffer supports printable characters that arrive as single key events
(e.g. ASCII and common accented and CJK characters), not combining marks or
characters outside the Basic Multilingual Plane. Character widths depend on the
terminal. Run `clj -M -m cuill.core --help` for CLI help without opening a terminal.

## Development

```bash
clojure -M:test
```

The tests use Lanterna's virtual terminal. Once dependencies are cached, no
display, interactive terminal, or network is needed.

## Project Status

This project is in early development. Contributions and feedback are welcome.

## Name

The name "cuill" is a portmanteau of "quill" and "Clojure". It is pronounced the same as "quill".

## License

This project is available as open source.
