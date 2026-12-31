# Patterns

This repo contains Clojure patterns that I want to raise and explore in isolation of a concrete codebase.

You can think of it as my version of [medley](https://github.com/weavejester/medley) or [clojure+](https://github.com/tonsky/clojure-plus).


## Stack metadata

In Clojure you can have metadata in values and refs. I think the ubiquitous `ctx` is actually a case of missing stack metadata.

There's a lot of things about a running program that want to give access to the current function under the assumption it is running under the correct context.
This is, of course, stateful, and thus should be used sparingly and not at all inside of pure functions.

Stack metadata is implemented as a dynamic binding and mirrors the existing `clojure.core` `meta`, `with-meta`, and `vary-meta` functions, as macros.
Function versions of these macros are available suffixed with `*`, similar to `with-bindings*`.

Usual caveats for dynamic bindings apply: they are captured by `future` but not by raw threads, and using it in lazy seqs gets the value at the time they are realized.

``` clojure
(require '[filipesilva.patterns.stack :as stack])

(defn greet []
  (str "Hello " (:user (stack/meta))))

(stack/meta)
;; => nil

(stack/with-meta (greet) {:user "Ada"})
;; => "Hello Ada"

(stack/with-meta
  (stack/vary-meta (stack/meta) assoc :request-id 1)
  {:user "Ada"})
;; => {:user "Ada", :request-id 1}

;; use do for more than one form
(stack/with-meta
  (do
    (println "Greeting" (:user (stack/meta)))
    (greet))
  {:user "Ada"})
;; Greeting Ada
;; => "Hello Ada"

;; futures keep the metadata of the stack that created them
@(stack/with-meta (future (greet)) {:user "Ada"})
;; => "Hello Ada"

;; with-meta* and vary-meta* are the function versions, and take a function of no arguments
(stack/with-meta* greet {:user "Ada"})
;; => "Hello Ada"

;; e.g. in ring middleware
(defn wrap-user [handler]
  (fn [request]
    (stack/vary-meta* #(handler request) assoc :user (:user request))))

(defn handler [_request]
  {:status 200 :body (greet)})

((wrap-user handler) {:user "Ada"})
;; => {:status 200, :body "Hello Ada"}
```


## Development

Start a server with [neorepl](https://github.com/nrepl/neorepl), and leave it running:

``` shell
neorepl server --aliases :test
```

Then, from another terminal:

``` shell
# start a REPL
neorepl
# reload what changed
neorepl reload
# run all the tests, or only some
neorepl test
neorepl test filipesilva.patterns.stack-test
```
