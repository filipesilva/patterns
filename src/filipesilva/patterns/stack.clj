(ns filipesilva.patterns.stack
  (:refer-clojure :exclude [meta with-meta vary-meta]))

(def ^:dynamic *meta* nil)

(defn meta
  "Returns the metadata of the current stack, or nil if there is none."
  []
  *meta*)

(defn with-meta*
  "Calls thunk with m as the stack metadata."
  [thunk m]
  (binding [*meta* (cast clojure.lang.IPersistentMap m)]
    (thunk)))

(defmacro with-meta
  "Evaluates form with m as the stack metadata."
  [form m]
  `(with-meta* (fn [] ~form) ~m))

(defn vary-meta*
  "Calls thunk with (apply f (meta) args) as the stack metadata."
  [thunk f & args]
  (with-meta* thunk (apply f (meta) args)))

(defmacro vary-meta
  "Evaluates form with (apply f (meta) args) as the stack metadata."
  [form f & args]
  `(vary-meta* (fn [] ~form) ~f ~@args))
