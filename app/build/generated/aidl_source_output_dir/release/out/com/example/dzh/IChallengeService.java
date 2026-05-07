/*
 * This file is auto-generated.  DO NOT MODIFY.
 * Using: /Users/himani/Library/Android/sdk/build-tools/36.0.0/aidl -p/Users/himani/Library/Android/sdk/platforms/android-36.1/framework.aidl -o/Users/himani/AndroidStudioProjects/DZH/app/build/generated/aidl_source_output_dir/release/out -I/Users/himani/AndroidStudioProjects/DZH/app/src/main/aidl -I/Users/himani/AndroidStudioProjects/DZH/app/src/release/aidl -I/Users/himani/.gradle/caches/9.3.1/transforms/209e6b03e6f26e22f8569385875c48d0/transformed/core-1.10.1/aidl -I/Users/himani/.gradle/caches/9.3.1/transforms/69413e1a2d43f5a721e584523170633c/transformed/versionedparcelable-1.1.1/aidl -d/var/folders/d9/ch1629lj5h994k32b_qkmvqc0000gn/T/aidl11368696902397593534.d /Users/himani/AndroidStudioProjects/DZH/app/src/main/aidl/com/example/dzh/IChallengeService.aidl
 *
 * DO NOT CHECK THIS FILE INTO A CODE TREE (e.g. git, etc..).
 * ALWAYS GENERATE THIS FILE FROM UPDATED AIDL COMPILER
 * AS A BUILD INTERMEDIATE ONLY. THIS IS NOT SOURCE CODE.
 */
package com.example.dzh;
public interface IChallengeService extends android.os.IInterface
{
  /** Default implementation for IChallengeService. */
  public static class Default implements com.example.dzh.IChallengeService
  {
    @Override public java.lang.String exchangePublicKeys(java.lang.String publicKey) throws android.os.RemoteException
    {
      return null;
    }
    @Override public java.lang.String getEncryptedChallenge() throws android.os.RemoteException
    {
      return null;
    }
    @Override public void sendEncryptedAuthCode(java.lang.String encryptedAuthCode) throws android.os.RemoteException
    {
    }
    @Override
    public android.os.IBinder asBinder() {
      return null;
    }
  }
  /** Local-side IPC implementation stub class. */
  public static abstract class Stub extends android.os.Binder implements com.example.dzh.IChallengeService
  {
    /** Construct the stub and attach it to the interface. */
    @SuppressWarnings("this-escape")
    public Stub()
    {
      this.attachInterface(this, DESCRIPTOR);
    }
    /**
     * Cast an IBinder object into an com.example.dzh.IChallengeService interface,
     * generating a proxy if needed.
     */
    public static com.example.dzh.IChallengeService asInterface(android.os.IBinder obj)
    {
      if ((obj==null)) {
        return null;
      }
      android.os.IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
      if (((iin!=null)&&(iin instanceof com.example.dzh.IChallengeService))) {
        return ((com.example.dzh.IChallengeService)iin);
      }
      return new com.example.dzh.IChallengeService.Stub.Proxy(obj);
    }
    @Override public android.os.IBinder asBinder()
    {
      return this;
    }
    @Override public boolean onTransact(int code, android.os.Parcel data, android.os.Parcel reply, int flags) throws android.os.RemoteException
    {
      java.lang.String descriptor = DESCRIPTOR;
      if (code >= android.os.IBinder.FIRST_CALL_TRANSACTION && code <= android.os.IBinder.LAST_CALL_TRANSACTION) {
        data.enforceInterface(descriptor);
      }
      if (code == INTERFACE_TRANSACTION) {
        reply.writeString(descriptor);
        return true;
      }
      switch (code)
      {
        case TRANSACTION_exchangePublicKeys:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          java.lang.String _result = this.exchangePublicKeys(_arg0);
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_getEncryptedChallenge:
        {
          java.lang.String _result = this.getEncryptedChallenge();
          reply.writeNoException();
          reply.writeString(_result);
          break;
        }
        case TRANSACTION_sendEncryptedAuthCode:
        {
          java.lang.String _arg0;
          _arg0 = data.readString();
          this.sendEncryptedAuthCode(_arg0);
          reply.writeNoException();
          break;
        }
        default:
        {
          return super.onTransact(code, data, reply, flags);
        }
      }
      return true;
    }
    private static class Proxy implements com.example.dzh.IChallengeService
    {
      private android.os.IBinder mRemote;
      Proxy(android.os.IBinder remote)
      {
        mRemote = remote;
      }
      @Override public android.os.IBinder asBinder()
      {
        return mRemote;
      }
      public java.lang.String getInterfaceDescriptor()
      {
        return DESCRIPTOR;
      }
      @Override public java.lang.String exchangePublicKeys(java.lang.String publicKey) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(publicKey);
          boolean _status = mRemote.transact(Stub.TRANSACTION_exchangePublicKeys, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      @Override public java.lang.String getEncryptedChallenge() throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        java.lang.String _result;
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          boolean _status = mRemote.transact(Stub.TRANSACTION_getEncryptedChallenge, _data, _reply, 0);
          _reply.readException();
          _result = _reply.readString();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
        return _result;
      }
      @Override public void sendEncryptedAuthCode(java.lang.String encryptedAuthCode) throws android.os.RemoteException
      {
        android.os.Parcel _data = android.os.Parcel.obtain();
        android.os.Parcel _reply = android.os.Parcel.obtain();
        try {
          _data.writeInterfaceToken(DESCRIPTOR);
          _data.writeString(encryptedAuthCode);
          boolean _status = mRemote.transact(Stub.TRANSACTION_sendEncryptedAuthCode, _data, _reply, 0);
          _reply.readException();
        }
        finally {
          _reply.recycle();
          _data.recycle();
        }
      }
    }
    static final int TRANSACTION_exchangePublicKeys = (android.os.IBinder.FIRST_CALL_TRANSACTION + 0);
    static final int TRANSACTION_getEncryptedChallenge = (android.os.IBinder.FIRST_CALL_TRANSACTION + 1);
    static final int TRANSACTION_sendEncryptedAuthCode = (android.os.IBinder.FIRST_CALL_TRANSACTION + 2);
  }
  /** @hide */
  public static final java.lang.String DESCRIPTOR = "com.example.dzh.IChallengeService";
  public java.lang.String exchangePublicKeys(java.lang.String publicKey) throws android.os.RemoteException;
  public java.lang.String getEncryptedChallenge() throws android.os.RemoteException;
  public void sendEncryptedAuthCode(java.lang.String encryptedAuthCode) throws android.os.RemoteException;
}
