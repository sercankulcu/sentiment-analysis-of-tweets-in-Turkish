# Sentiment Analysis of Turkish Tweets

[![build](https://github.com/sercankulcu/sentiment-analysis-of-tweets-in-Turkish/actions/workflows/build.yml/badge.svg)](https://github.com/sercankulcu/sentiment-analysis-of-tweets-in-Turkish/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/Java-8%2B-orange)
![Weka](https://img.shields.io/badge/Weka-3.6-blue)

A small web application that classifies a Turkish tweet as **positive** or **negative**. Type a
tweet into the page, and five machine-learning models trained with [Weka](https://waikato.github.io/weka-wiki/)
give their predictions side by side, together with a majority vote. The repository also contains
a labelled data set of 6,000 Turkish tweets.

![The web interface](screenshot.png)

## Models

All five models are Weka `FilteredClassifier`s: a string-to-word-vector filter turns the tweet into
word counts, and a classifier makes the prediction.

| Model | File |
|---|---|
| Naive Bayes | `models/naivebayes.model` |
| Multinomial Naive Bayes | `models/multinomial.model` |
| Complement Naive Bayes | `models/complement.model` |
| Support vector machine (LibSVM) | `models/libsvm.model` |
| J48 decision tree | `models/j48.model` |

Before classification the tweet is lower-cased with Turkish rules (İ → i, I → ı) and reduced to
letters and spaces. The page shows each model's prediction and the majority vote of the five.

## Data set

`training data/` holds 6,000 Turkish tweets collected in 2015, one per line (UTF-8):

| File | Tweets | Label |
|---|---|---|
| `negative.txt` | 3,000 | negative |
| `positive.txt` | 1,552 | positive |
| `notr.txt` | 1,448 | neutral |

`demo.arff` is a small Weka file in the format used for training. The models distinguish positive
from negative tweets; the neutral tweets are included for further experiments.

## Running

Requirements: Java 8 or later. All libraries are in `lib/`.

**From the command line**, in the repository root (the models are loaded from `./models`):

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/SentimentAnalyzer/SentimentAnalyzer.java
java -cp "lib/*:bin" SentimentAnalyzer.SentimentAnalyzer
```

On Windows use `;` instead of `:` in the class path. Then open <http://localhost:11111/>. A
different port can be given as an argument, for example `... SentimentAnalyzer.SentimentAnalyzer 8080`.

**In Eclipse**: File → Import → Existing Projects into Workspace, select this folder, then run
`SentimentAnalyzer` as a Java application. The working directory must be the project folder.

## How it works

`src/SentimentAnalyzer/SentimentAnalyzer.java` is the whole application. It loads the five models at
start-up and runs an embedded [Jetty](https://jetty.org/) web server. `GET /` shows the form;
`POST /analysis` classifies the submitted tweet and shows the results. Requests are read as UTF-8,
and the tweet is HTML-escaped before it is shown again.

## Libraries

| Library | Version | License |
|---|---|---|
| Weka (`weka.jar`) | 3.6.15 | GPL |
| LIBSVM (`libsvm.jar`) | 3.17 | BSD-style LIBSVM license |
| Jetty (`jetty-*.jar`) | 7.6.16 | Apache 2.0 / EPL 1.0 |
| Servlet API (`servlet-api-2.5.jar`) | 2.5 | Apache 2.0 |

## History

Written as a course assignment during my Ph.D. studies in Computer Engineering at TOBB ETU
(TOBB University of Economics and Technology, 2014-2017).

## Related

- [sentiment-analysis-using-combined-different-algorithms](https://github.com/sercankulcu/sentiment-analysis-using-combined-different-algorithms):
  the same kind of models combined by a majority vote and evaluated on labelled tweets.

## License

The application code and the data set are released under the [MIT License](LICENSE). The bundled
libraries keep their own licenses (see the table above).
