(ns filipesilva.patterns.stack-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [filipesilva.patterns.stack :as stack]))

(defn user []
  (:user (stack/meta)))

(deftest meta-test
  (is (nil? (stack/meta))))

(deftest with-meta-test
  (testing "is visible down the stack"
    (is (= "ada" (stack/with-meta (user) {:user "ada"}))))
  (testing "replaces the outer metadata, and restores it after"
    (is (= [{:b 2} {:a 1}]
           (stack/with-meta
             [(stack/with-meta (stack/meta) {:b 2}) (stack/meta)]
             {:a 1}))))
  (testing "is restored after a throw"
    (is (thrown? Exception (stack/with-meta (throw (Exception.)) {:a 1})))
    (is (nil? (stack/meta))))
  (testing "is visible in futures"
    (is (= "ada" (stack/with-meta @(future (user)) {:user "ada"})))))

(deftest vary-meta-test
  (testing "starts from nil"
    (is (= {:a 1} (stack/vary-meta (stack/meta) assoc :a 1))))
  (testing "adds to the outer metadata, and restores it after"
    (is (= [{:a 1 :b 2} {:a 1}]
           (stack/with-meta
             [(stack/vary-meta (stack/meta) assoc :b 2) (stack/meta)]
             {:a 1})))))

(deftest fn-versions-test
  (is (= "ada" (stack/with-meta* user {:user "ada"})))
  (is (= {:a 1 :b 2}
         (stack/with-meta* #(stack/vary-meta* stack/meta assoc :b 2) {:a 1})))
  (is (nil? (stack/meta))))

(deftest only-maps-test
  (testing "accepts maps and nil"
    (is (= {:a 1} (stack/with-meta (stack/meta) {:a 1})))
    (is (nil? (stack/with-meta (stack/meta) nil))))
  (testing "throws for anything else, like clojure.core"
    (is (thrown? ClassCastException (stack/with-meta (stack/meta) 1)))
    (is (thrown? ClassCastException (stack/vary-meta (stack/meta) (constantly 1))))))
