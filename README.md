<p align="center"><img src="docs/assets/banner.png" alt="cuill: A terminal text editor experiment in Clojure, so far only a Lanterna demo" width="880"></p>

<p align="center"><strong>A terminal text editor experiment in Clojure, so far only a Lanterna demo</strong></p>

<p align="center"><a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/clojure-cuill" alt="License"></a> <a href="https://github.com/conao3/clojure-cuill/stargazers"><img src="https://img.shields.io/github/stars/conao3/clojure-cuill?style=flat" alt="GitHub stars"></a></p>

<p align="center"><a href="#installation">Installation</a> | <a href="#usage">Usage</a> | <a href="#license">License</a></p>

<h1>cuill</h1>

A terminal-based text editor inspired by Emacs, written in Clojure.

## Overview

cuill is an experimental text editor that aims to bring the extensibility and power of Emacs to the Clojure ecosystem. Built on top of [Lanterna](https://github.com/mabe02/lanterna), it provides a cross-platform terminal UI experience.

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

Run the editor:

```bash
clj -M -m cuill.core
```

On NixOS, which has no `/bin/stty`, pass the path to `stty`:

```bash
clj -J-Dcom.googlecode.lanterna.terminal.UnixTerminal.sttyCommand=/run/current-system/sw/bin/stty -M -m cuill.core
```

<img src="images/editor.png" width="836" alt="cuill drawing Hello, then Yello in yellow on blue, in a terminal">

The current build draws this demo text and exits. The screenshot was taken in the foot terminal.

## Project Status

This project is in early development. Contributions and feedback are welcome.

## Name

The name "cuill" is a portmanteau of "quill" and "Clojure". It is pronounced the same as "quill".

## License

This project is available as open source.
