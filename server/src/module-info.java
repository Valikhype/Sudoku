module server {

    requires java.rmi;
    requires shared;

    opens algorithms to java.rmi;
    exports algorithms;
}
